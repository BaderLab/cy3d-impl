package org.baderlab.cy3d.internal;

//import static org.lwjgl.opengles.GLES20.*;
//import static org.lwjgl.opengles.GLES30.*;
import static org.lwjgl.opengl.GL.createCapabilities;
import static org.lwjgl.opengl.GL11.*;

import java.awt.BorderLayout;
import java.awt.Canvas;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.print.Printable;
import java.util.Properties;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.swing.*;

import org.baderlab.cy3d.internal.event.EventBusProvider;
import org.baderlab.cy3d.internal.graphics.GraphicsConfiguration;
import org.baderlab.cy3d.internal.task.TaskFactoryListener;
import org.cytoscape.ding.icon.VisualPropertyIconFactory;
import org.cytoscape.model.CyNetwork;
import org.cytoscape.view.model.CyNetworkView;
import org.cytoscape.view.model.View;
import org.cytoscape.view.model.VisualLexicon;
import org.cytoscape.view.model.VisualProperty;
import org.cytoscape.view.presentation.RenderingEngine;
import org.cytoscape.work.swing.DialogTaskManager;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.awt.AWTGLCanvas;
import org.lwjgl.opengl.awt.GLData;

/** 
 * This class represents a Cy3DRenderingEngine, responsible for
 * creating a rendering of a {@link CyNetwork}.
 */
class Cy3DRenderingEngine implements RenderingEngine<CyNetwork> {
	
	private final CyNetworkView networkView;
	private final VisualLexicon visualLexicon;
	
//	private GLJPanel panel;C
	private Properties props;
	
	private ScheduledExecutorService scheduler;
	
	
	public Cy3DRenderingEngine(
			JComponent component,
			JComponent inputComponent,
			CyNetworkView viewModel, 
			VisualLexicon visualLexicon, 
			EventBusProvider eventBusProvider, 
			GraphicsConfiguration configuration,
			TaskFactoryListener taskFactoryListener, 
			DialogTaskManager taskManager) {
		
		this.networkView = viewModel;
		this.visualLexicon = visualLexicon;
		this.props = new Properties();
		
		setUpCanvas(component, inputComponent, configuration, eventBusProvider, taskFactoryListener, taskManager);
	}
	
	
	/** Set up the canvas by creating and placing it, along with a Graphics
	 * object, into the container
	 * 
	 * @param container A container in the GUI window used to contain
	 * the rendered results
	 */
	private void setUpCanvas(JComponent container, JComponent inputComponent, 
			                 GraphicsConfiguration configuration, EventBusProvider eventBusProvider, 
			                 TaskFactoryListener taskFactoryListener, DialogTaskManager taskManager) {
		
		// OpenGL ES 3.0, for compatibility with WebGL2, why? because we might want to share shaders with cytoscape.js in the future
//		GLData glData = new GLData();
//		glData.majorVersion = 3;
//		glData.minorVersion = 0;
//		glData.profile = GLData.Profile.CORE;
//		glData.api = GLData.API.GLES;
		
		GLData glData = new GLData();
		
		var glCanvas = new AWTGLCanvas(glData) {
            private static final long serialVersionUID = 1L;
            @Override
            public void initGL() {
                System.out.println("OpenGL version: " + effective.majorVersion + "." + effective.minorVersion + " (Profile: " + effective.profile + ")");
                createCapabilities();
                glClearColor(0.3f, 0.4f, 0.5f, 1);
            }
            @Override
            public void paintGL() {
                int w = getFramebufferWidth();
                int h = getFramebufferHeight();
                float aspect = (float) w / h;
                double now = System.currentTimeMillis() * 0.001;
                float width = (float) Math.abs(Math.sin(now * 0.3));
                glClear(GL_COLOR_BUFFER_BIT);
                glViewport(0, 0, w, h);
                glBegin(GL_QUADS);
                glColor3f(0.4f, 0.6f, 0.8f);
                glVertex2f(-0.75f * width / aspect, 0.0f);
                glVertex2f(0, -0.75f);
                glVertex2f(+0.75f * width/ aspect, 0);
                glVertex2f(0, +0.75f);
                glEnd();
                swapBuffers();
            }
        };
		
		
		var panel = layoutCanvas(container, glCanvas);
		
		
//		GLProfile profile = GLProfile.getDefault(); // Use the system's default version of OpenGL
//		GLCapabilities capabilities = new GLCapabilities(profile);
//		capabilities.setHardwareAccelerated(true);
//		capabilities.setDoubleBuffered(true);
//		
//		panel = new GLJPanel(capabilities); // GLJPanel is meant to be used with JInternalFrame
//		panel.setIgnoreRepaint(true); // TODO: check if negative effects produced by this
//		//panel.setDoubleBuffered(true);
		
//		EventBus eventBus = eventBusProvider.getEventBus(networkView);
//
//		GraphicsData graphicsData = new GraphicsData(visualLexicon, eventBus, panel, inputComponent);
//		graphicsData.setTaskFactoryListener(taskFactoryListener);
//		graphicsData.setTaskManager(taskManager);
//		
//		var renderEventListener = new RenderEventListener(networkView, configuration, graphicsData);
//		panel.addGLEventListener(renderEventListener);
		

//		configuration.initializeFrame(container, inputComponent);
//		
		// Check if the view model has changed approximately 60 times per second
//		scheduler = Executors.newScheduledThreadPool(1);
//		scheduler.scheduleAtFixedRate(() -> {
//			if(networkView.dirty(true)) {
//				panel.repaint();
//			}
//		}, 0, 20, TimeUnit.MILLISECONDS);
		
		Runnable renderLoop = new Runnable() {
			@Override
            public void run() {
				if (!glCanvas.isValid()) {
                    GL.setCapabilities(null);
                    return;
                }
				glCanvas.render();
				SwingUtilities.invokeLater(this);
			}
		};
		SwingUtilities.invokeLater(renderLoop);
			
//		
//		// Also update the panel if the renderer's internal state changes, eg on mouse input
//		eventBus.register(new Object() {
//			@Subscribe
//			public void handleUpdateNetworkViewEvent(UpdateNetworkViewEvent e) {
//				panel.repaint();
//			}
//		});
//		
//		var networkViewListener = new Cy3DNetworkViewListener(graphicsData, networkView);
//		networkView.addNetworkViewListener(networkViewListener);
	}
	
	private static JPanel layoutCanvas(JComponent container, Canvas canvas) {
		JPanel panel = new JPanel(new BorderLayout());
		panel.add(canvas, BorderLayout.CENTER);
		
		if (container instanceof RootPaneContainer rootPaneContainer) {
			var pane = rootPaneContainer.getContentPane();
			pane.setLayout(new BorderLayout());
			pane.add(panel, BorderLayout.CENTER);
		} else {
			container.setLayout(new BorderLayout());
			container.add(panel, BorderLayout.CENTER);
		}
		
		return panel;
	}
	
	@Override
	public View<CyNetwork> getViewModel() {
		return networkView;
	}

	@Override
	public VisualLexicon getVisualLexicon() {
		return visualLexicon;
	}

	@Override
	public Properties getProperties() {
		return props; // can't return null or (File > Print) won't work
	}
	
	@Override
	public Printable createPrintable() {
		return null;
	}

	@Override
	public Image createImage(int width, int height) {
//		Image image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB_PRE);		
//
//		Dimension panelSize = panel.getSize();
//		
//		panel.setSize(width, height);
//		panel.paint(image.getGraphics());
//		panel.setSize(panelSize);
//		
//		return image;
		return null;
	}

	@Override
	public <V> Icon createIcon(VisualProperty<V> vp, V value, int w, int h) {
		return VisualPropertyIconFactory.createIcon(value, w, h);
	}

	@Override
	public void printCanvas(final Graphics printCanvas) {
//		double scaleX = (double)panel.getWidth()  / (double)panel.getSurfaceWidth();
//		double scaleY = (double)panel.getHeight() / (double)panel.getSurfaceHeight();
//		
//		AWTPrintLifecycle.Context ctx = AWTPrintLifecycle.Context.setupPrint(panel, scaleX, scaleY, 0, -1, -1);
//		try {
//			AWTEDTExecutor.singleton.invoke(true, new Runnable() {
//				public void run() {
//					panel.print(printCanvas);
//				}
//			});
//		} finally {
//			ctx.releasePrint();
//		}
	}
	
	@Override
	public String getRendererId() {
		return Cy3DNetworkViewRenderer.ID;
	}
	
	@Override
	public void dispose() {
		System.out.println("Cy3DRenderingEngine.dispose()");
		try {
			scheduler.shutdownNow();
			scheduler.awaitTermination(10, TimeUnit.SECONDS);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}
}
