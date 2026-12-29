package org.baderlab.cy3d.internal.opengl;

import static org.lwjgl.opengl.CGL.*;

import org.lwjgl.PointerBuffer;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GLCapabilities;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.Platform;

/**
 * An OpenGL core profile context that isn't attached to any window. 
 * It has no default framebuffer, everything must be drawn into a framebuffer object.
 * 
 * Only implemented for macOS so far. Windows (WGL) and Linux (GLX or EGL) need their own versions 
 * of create, makeCurrent and destroy.
 */
class OffscreenGLContext {

	private final long context;
	private final GLCapabilities capabilities;

	private long previousContext;
	private GLCapabilities previousCapabilities;


	/**
	 * @throws IllegalStateException if the context can't be created
	 * @throws UnsupportedOperationException if this platform isn't supported yet
	 */
	OffscreenGLContext() {
		if(Platform.get() != Platform.MACOSX)
			throw new UnsupportedOperationException("Cy3D offscreen rendering is not implemented yet on " + Platform.get().getName());

		context = createCGLContext();

		savePrevious();
		try {
			check(CGLSetCurrentContext(context), "CGLSetCurrentContext");
			capabilities = GL.createCapabilities();
		} catch(RuntimeException | Error e) {
			release();
			CGLDestroyContext(context);
			throw e;
		}
		release();
	}

	private static long createCGLContext() {
		try(MemoryStack stack = MemoryStack.stackPush()) {
			// Asking for 3.2 core gives the newest core version available, which is 4.1 on current Macs.
			var attributes = stack.ints(
				kCGLPFAOpenGLProfile, kCGLOGLPVersion_3_2_Core,
				kCGLPFAColorSize, 24,
				kCGLPFAAlphaSize, 8,
				kCGLPFAAccelerated,
				kCGLPFAAllowOfflineRenderers,
				0
			);
			PointerBuffer pixelFormat = stack.callocPointer(1);
			check(CGLChoosePixelFormat(attributes, pixelFormat, stack.callocInt(1)), "CGLChoosePixelFormat");
			if(pixelFormat.get(0) == 0)
				throw new IllegalStateException("No suitable OpenGL pixel format found");

			try {
				PointerBuffer result = stack.callocPointer(1);
				check(CGLCreateContext(pixelFormat.get(0), 0, result), "CGLCreateContext");
				return result.get(0);
			} finally {
				CGLDestroyPixelFormat(pixelFormat.get(0));
			}
		}
	}

	/** Must be paired with a call to {@link #release()}. */
	void makeCurrent() {
		savePrevious();
		check(CGLSetCurrentContext(context), "CGLSetCurrentContext");
		GL.setCapabilities(capabilities);
	}

	/** Restores whatever context was current before, so that we don't interfere with other users of OpenGL on this thread. */
	void release() {
		CGLSetCurrentContext(previousContext);
		GL.setCapabilities(previousCapabilities);
	}

	/** The context must not be current. */
	void destroy() {
		CGLDestroyContext(context);
	}

	private void savePrevious() {
		previousContext = CGLGetCurrentContext();
		previousCapabilities = currentCapabilities();
	}

	private static GLCapabilities currentCapabilities() {
		try {
			return GL.getCapabilities();
		} catch(IllegalStateException e) {
			return null; // LWJGL throws if none are set
		}
	}

	private static void check(int error, String function) {
		if(error != kCGLNoError)
			throw new IllegalStateException(function + " failed: " + CGLErrorString(error));
	}
}
