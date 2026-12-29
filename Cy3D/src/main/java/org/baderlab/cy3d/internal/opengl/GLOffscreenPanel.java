package org.baderlab.cy3d.internal.opengl;

import static org.lwjgl.opengl.GL32C.*;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.nio.IntBuffer;

import javax.swing.JPanel;

import org.lwjgl.system.MemoryUtil;

/**
 * A lightweight Swing component that shows OpenGL content, similar to JOGL's GLJPanel.
 * <p>
 * Cytoscape puts the Navigator, tool panels and popups on top of the network view, and nests the 
 * view inside several root panes. A heavyweight canvas (such as AWTGLCanvas) can't take part in that because its native
 * surface always covers the Swing components. This panel renders into a framebuffer object instead, then copies the 
 * pixels to an image that is painted like any other Swing content.
 * <p>
 * A frame is rendered every time the panel is painted, call {@link #repaint()} to request a new one.
 */
@SuppressWarnings("serial")
public class GLOffscreenPanel extends JPanel {

	private final GLRenderer renderer;

	// null until the first paint, and after the resources have been released
	private OffscreenGLContext context;
	private boolean rendererInitialized;
	private String errorMessage;

	private int framebuffer;
	private int colorBuffer;
	private int depthBuffer;
	private IntBuffer pixels;
	private BufferedImage image;


	public GLOffscreenPanel(GLRenderer renderer) {
		this.renderer = renderer;
		setOpaque(true);
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		if(getWidth() <= 0 || getHeight() <= 0)
			return;

		if(errorMessage == null) {
			try {
				// On a HiDPI display there are more physical pixels than Swing units.
				var transform = ((Graphics2D) g).getTransform();
				int width  = Math.max(1, (int) Math.ceil(getWidth()  * Math.hypot(transform.getScaleX(), transform.getShearY())));
				int height = Math.max(1, (int) Math.ceil(getHeight() * Math.hypot(transform.getScaleY(), transform.getShearX())));

				renderFrame(width, height);
				g.drawImage(image, 0, 0, getWidth(), getHeight(), null);
				return;
			} catch(RuntimeException | LinkageError e) {
				// Don't try again on every repaint
				e.printStackTrace();
				errorMessage = "Cy3D could not render: " + e.getMessage();
				releaseGL();
			}
		}

		g.setColor(Color.RED);
		g.drawString(errorMessage, 10, 20);
	}

	private void renderFrame(int requestedWidth, int requestedHeight) {
		if(context == null)
			context = new OffscreenGLContext();

		context.makeCurrent();
		try {
			// Printing can ask for very large sizes, in that case the image gets scaled up when it's drawn.
			int maxSize = glGetInteger(GL_MAX_RENDERBUFFER_SIZE);
			int width  = Math.min(requestedWidth,  maxSize);
			int height = Math.min(requestedHeight, maxSize);

			if(!rendererInitialized) {
				renderer.init();
				rendererInitialized = true;
			}
			if(image == null || image.getWidth() != width || image.getHeight() != height)
				resizeFramebuffer(width, height);

			glBindFramebuffer(GL_FRAMEBUFFER, framebuffer);
			glViewport(0, 0, width, height);
			renderer.render(width, height);

			readPixels(width, height);
		} finally {
			context.release();
		}
	}

	private void resizeFramebuffer(int width, int height) {
		deleteFramebuffer();

		colorBuffer = glGenRenderbuffers();
		glBindRenderbuffer(GL_RENDERBUFFER, colorBuffer);
		glRenderbufferStorage(GL_RENDERBUFFER, GL_RGBA8, width, height);

		depthBuffer = glGenRenderbuffers();
		glBindRenderbuffer(GL_RENDERBUFFER, depthBuffer);
		glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT24, width, height);

		framebuffer = glGenFramebuffers();
		glBindFramebuffer(GL_FRAMEBUFFER, framebuffer);
		glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_RENDERBUFFER, colorBuffer);
		glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, depthBuffer);

		int status = glCheckFramebufferStatus(GL_FRAMEBUFFER);
		if(status != GL_FRAMEBUFFER_COMPLETE)
			throw new IllegalStateException("Incomplete framebuffer: 0x" + Integer.toHexString(status));

		pixels = MemoryUtil.memAllocInt(width * height);
		image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
	}

	/** Copy the framebuffer to the image. The rows are reversed because OpenGL's origin is at the bottom left. */
	private void readPixels(int width, int height) {
		glBindFramebuffer(GL_READ_FRAMEBUFFER, framebuffer);
		glReadPixels(0, 0, width, height, GL_BGRA, GL_UNSIGNED_INT_8_8_8_8_REV, pixels);

		int[] data = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
		for(int y = 0; y < height; y++) {
			pixels.get((height - 1 - y) * width, data, y * width, width);
		}
	}

	private void deleteFramebuffer() {
		glDeleteFramebuffers(framebuffer);
		glDeleteRenderbuffers(colorBuffer);
		glDeleteRenderbuffers(depthBuffer);
		framebuffer = colorBuffer = depthBuffer = 0;
		MemoryUtil.memFree(pixels);
		pixels = null;
		image = null;
	}

	/** Free all native resources. They are created again if the panel is painted after this. Must be called on the EDT. */
	public void releaseGL() {
		if(context == null)
			return;

		context.makeCurrent();
		try {
			if(rendererInitialized)
				renderer.dispose();
			deleteFramebuffer();
		} finally {
			rendererInitialized = false;
			context.release();
			context.destroy();
			context = null;
		}
	}

	@Override
	public void removeNotify() {
		releaseGL(); // also happens when the view is detached into its own window
		super.removeNotify();
	}
}
