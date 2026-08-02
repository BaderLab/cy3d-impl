package org.baderlab.cy3d.internal;

import static org.lwjgl.opengles.GLES20.*;
import static org.lwjgl.opengles.GLES30.*;

import java.nio.FloatBuffer;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.awt.AWTGLCanvas;
import org.lwjgl.opengl.awt.GLData;

@SuppressWarnings("serial")
public class TriangleCanvas extends AWTGLCanvas {

	private int program;
	private int vao;
	private boolean initialized;

	public TriangleCanvas(GLData data) {
		super(data);
	}

	@Override
	public void initGL() {

		GL.createCapabilities();

		String vertexShaderSource = """
			#version 300 es
			layout(location = 0) in vec2 position;
			void main() {
			    gl_Position = vec4(position, 0.0, 1.0);
			}
			""";

		String fragmentShaderSource = """
			#version 300 es
			precision mediump float;
			out vec4 fragColor;
			void main() {
			    fragColor = vec4(0.2, 0.8, 0.3, 1.0);
			}
			""";

		int vs = compileShader(GL_VERTEX_SHADER, vertexShaderSource);
		int fs = compileShader(GL_FRAGMENT_SHADER, fragmentShaderSource);

		program = glCreateProgram();
		glAttachShader(program, vs);
		glAttachShader(program, fs);
		glLinkProgram(program);

		if (glGetProgrami(program, GL_LINK_STATUS) == GL_FALSE) {
			throw new RuntimeException(glGetProgramInfoLog(program));
		}

		glDeleteShader(vs);
		glDeleteShader(fs);

		float[] vertices = { 0.0f, 0.6f, -0.6f, -0.6f, 0.6f, -0.6f };

		vao = glGenVertexArrays();
		int vbo = glGenBuffers();

		glBindVertexArray(vao);

		glBindBuffer(GL_ARRAY_BUFFER, vbo);

		FloatBuffer buffer = BufferUtils.createFloatBuffer(vertices.length);
		buffer.put(vertices).flip();

		glBufferData(GL_ARRAY_BUFFER, buffer, GL_STATIC_DRAW);

		glVertexAttribPointer(0, 2, GL_FLOAT, false, 2 * Float.BYTES, 0);

		glEnableVertexAttribArray(0);

		glBindVertexArray(0);

		initialized = true;
	}

	@Override
	public void paintGL() {

		if (!initialized) {
			return;
		}

		glViewport(0, 0, getWidth(), getHeight());

		glClearColor(0.1f, 0.1f, 0.15f, 1.0f);
		glClear(GL_COLOR_BUFFER_BIT);

		glUseProgram(program);

		glBindVertexArray(vao);
		glDrawArrays(GL_TRIANGLES, 0, 3);

		swapBuffers();
	}

	public void render() {
		repaint();
	}

	private int compileShader(int type, String source) {

		int shader = glCreateShader(type);

		glShaderSource(shader, source);
		glCompileShader(shader);

		if (glGetShaderi(shader, GL_COMPILE_STATUS) == GL_FALSE) {
			throw new RuntimeException(glGetShaderInfoLog(shader));
		}

		return shader;
	}
}
