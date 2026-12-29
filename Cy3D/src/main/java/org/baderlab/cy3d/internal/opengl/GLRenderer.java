package org.baderlab.cy3d.internal.opengl;

/**
 * Draws the contents of a {@link GLOffscreenPanel}. 
 * All methods are called on the EDT with the panel's OpenGL context current.
 */
public interface GLRenderer {

	/** Called once after a context has been created. May be called again if the panel had to create a new context. */
	void init();

	/**
	 * Draw one frame. The target framebuffer is bound and the viewport is already set.
	 * Implementations must not bind framebuffer 0, an offscreen context doesn't have one.
	 * 
	 * @param width framebuffer width in physical pixels (not Swing units)
	 * @param height framebuffer height in physical pixels (not Swing units)
	 */
	void render(int width, int height);

	/** Called before the context is destroyed. */
	void dispose();

}
