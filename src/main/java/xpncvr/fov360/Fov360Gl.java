package xpncvr.fov360;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.shaders.ProgramManager;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

final class Fov360Gl {
	private static final int UBO_BINDING = 0;

	private static int emptyVao = 0;

	private Fov360Gl() {
	}

	static int createProgram(String vertexPath, String fragmentPath, String uboName, String... samplers) {
		int vertex = compile(GL20.GL_VERTEX_SHADER, vertexPath);
		int fragment = compile(GL20.GL_FRAGMENT_SHADER, fragmentPath);
		int program = GlStateManager.glCreateProgram();
		GL20.glAttachShader(program, vertex);
		GL20.glAttachShader(program, fragment);
		GL20.glLinkProgram(program);
		GL20.glDetachShader(program, vertex);
		GL20.glDetachShader(program, fragment);
		GL20.glDeleteShader(vertex);
		GL20.glDeleteShader(fragment);
		if (GL20.glGetProgrami(program, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
			String log = GL20.glGetProgramInfoLog(program);
			GlStateManager.glDeleteProgram(program);
			throw new IllegalStateException("fov360 program link failed (" + fragmentPath + "): " + log);
		}
		int block = GL31.glGetUniformBlockIndex(program, uboName);
		if (block != GL31.GL_INVALID_INDEX) {
			GL31.glUniformBlockBinding(program, block, UBO_BINDING);
		}
		int previous = GlStateManager._getInteger(GL20.GL_CURRENT_PROGRAM);
		ProgramManager.glUseProgram(program);
		for (int i = 0; i < samplers.length; i++) {
			int location = GL20.glGetUniformLocation(program, samplers[i]);
			if (location != -1) {
				GL20.glUniform1i(location, i);
			}
		}
		ProgramManager.glUseProgram(previous);
		return program;
	}

	private static int compile(int type, String path) {
		String source;
		try (InputStream in = Fov360Gl.class.getResourceAsStream(path)) {
			if (in == null) {
				throw new IOException("missing resource " + path);
			}
			source = new String(in.readAllBytes(), StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new IllegalStateException("fov360 could not read shader " + path, e);
		}
		int shader = GL20.glCreateShader(type);
		GL20.glShaderSource(shader, source);
		GL20.glCompileShader(shader);
		if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
			String log = GL20.glGetShaderInfoLog(shader);
			GL20.glDeleteShader(shader);
			throw new IllegalStateException("fov360 shader compile failed (" + path + "): " + log);
		}
		return shader;
	}

	static int createBuffer() {
		return GlStateManager._glGenBuffers();
	}

	static void upload(int buffer, ByteBuffer data) {
		GlStateManager._glBindBuffer(GL31.GL_UNIFORM_BUFFER, buffer);
		GlStateManager._glBufferData(GL31.GL_UNIFORM_BUFFER, data, GL15.GL_DYNAMIC_DRAW);
		GlStateManager._glBindBuffer(GL31.GL_UNIFORM_BUFFER, 0);
	}

	static void draw(RenderTarget out, int program, int ubo, int[] textures, int vertices) {
		RenderSystem.assertOnRenderThread();
		if (emptyVao == 0) {
			emptyVao = GlStateManager._glGenVertexArrays();
		}
		int previousProgram = GlStateManager._getInteger(GL20.GL_CURRENT_PROGRAM);
		int previousVao = GlStateManager._getInteger(GL30.GL_VERTEX_ARRAY_BINDING);
		int previousActive = GlStateManager._getActiveTexture();

		out.bindWrite(true);
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.disableBlend();
		RenderSystem.disableCull();
		RenderSystem.colorMask(true, true, true, true);

		ProgramManager.glUseProgram(program);
		GL30.glBindBufferBase(GL31.GL_UNIFORM_BUFFER, UBO_BINDING, ubo);
		for (int i = 0; i < textures.length; i++) {
			GlStateManager._activeTexture(GL13.GL_TEXTURE0 + i);
			GlStateManager._bindTexture(textures[i]);
			GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
			GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
			GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
			GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
		}
		GlStateManager._glBindVertexArray(emptyVao);
		GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, vertices);

		GlStateManager._glBindVertexArray(previousVao);
		GL30.glBindBufferBase(GL31.GL_UNIFORM_BUFFER, UBO_BINDING, 0);
		ProgramManager.glUseProgram(previousProgram);
		for (int i = textures.length - 1; i >= 0; i--) {
			GlStateManager._activeTexture(GL13.GL_TEXTURE0 + i);
			GlStateManager._bindTexture(0);
		}
		GlStateManager._activeTexture(previousActive);
		RenderSystem.enableCull();
		RenderSystem.depthMask(true);
		RenderSystem.enableDepthTest();
	}

	static void copyColor(RenderTarget src, RenderTarget dst) {
		int previousRead = GlStateManager._getInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
		int previousDraw = GlStateManager._getInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
		GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, src.frameBufferId);
		GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, dst.frameBufferId);
		GlStateManager._glBlitFrameBuffer(0, 0, src.width, src.height, 0, 0, dst.width, dst.height, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_LINEAR);
		GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, previousRead);
		GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, previousDraw);
	}
}
