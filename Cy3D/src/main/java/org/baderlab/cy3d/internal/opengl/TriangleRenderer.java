package org.baderlab.cy3d.internal.opengl;

import static org.lwjgl.opengl.GL33C.*;

/**
 * Draws a single triangle, to prove that OpenGL rendering works.
 */
public class TriangleRenderer implements GLRenderer {

	private static final String VERTEX_SHADER = """
		#version 330 core
		layout(location = 0) in vec2 position;
		layout(location = 1) in vec3 color;
		out vec3 vertexColor;
		void main() {
		    vertexColor = color;
		    gl_Position = vec4(position, 0.0, 1.0);
		}
		""";

	private static final String FRAGMENT_SHADER = """
		#version 330 core
		in vec3 vertexColor;
		out vec4 fragColor;
		void main() {
		    fragColor = vec4(vertexColor, 1.0);
		}
		""";

	// x, y, r, g, b
	private static final float[] VERTICES = {
		 0.0f,  0.6f,  1.0f, 0.0f, 0.0f,
		-0.6f, -0.6f,  0.0f, 1.0f, 0.0f,
		 0.6f, -0.6f,  0.0f, 0.0f, 1.0f,
	};

	private int program;
	private int vao;
	private int vbo;


	@Override
	public void init() {
		System.out.println("Cy3D - OpenGL version: " + glGetString(GL_VERSION) + ", renderer: " + glGetString(GL_RENDERER));

		program = createProgram();

		vao = glGenVertexArrays();
		glBindVertexArray(vao);
		vbo = glGenBuffers();
		glBindBuffer(GL_ARRAY_BUFFER, vbo);
		glBufferData(GL_ARRAY_BUFFER, VERTICES, GL_STATIC_DRAW);

		int stride = 5 * Float.BYTES;
		glVertexAttribPointer(0, 2, GL_FLOAT, false, stride, 0);
		glEnableVertexAttribArray(0);
		glVertexAttribPointer(1, 3, GL_FLOAT, false, stride, 2 * Float.BYTES);
		glEnableVertexAttribArray(1);
	}

	@Override
	public void render(int width, int height) {
		glClearColor(0.1f, 0.1f, 0.15f, 1.0f);
		glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

		glUseProgram(program);
		glBindVertexArray(vao);
		glDrawArrays(GL_TRIANGLES, 0, 3);
	}

	@Override
	public void dispose() {
		glDeleteBuffers(vbo);
		glDeleteVertexArrays(vao);
		glDeleteProgram(program);
	}

	private static int createProgram() {
		int vs = compileShader(GL_VERTEX_SHADER, VERTEX_SHADER);
		int fs = compileShader(GL_FRAGMENT_SHADER, FRAGMENT_SHADER);

		int program = glCreateProgram();
		glAttachShader(program, vs);
		glAttachShader(program, fs);
		glLinkProgram(program);
		glDeleteShader(vs);
		glDeleteShader(fs);

		if(glGetProgrami(program, GL_LINK_STATUS) == GL_FALSE)
			throw new IllegalStateException("Shader program failed to link: " + glGetProgramInfoLog(program));
		return program;
	}

	private static int compileShader(int type, String source) {
		int shader = glCreateShader(type);
		glShaderSource(shader, source);
		glCompileShader(shader);

		if(glGetShaderi(shader, GL_COMPILE_STATUS) == GL_FALSE)
			throw new IllegalStateException("Shader failed to compile: " + glGetShaderInfoLog(shader));
		return shader;
	}
}
