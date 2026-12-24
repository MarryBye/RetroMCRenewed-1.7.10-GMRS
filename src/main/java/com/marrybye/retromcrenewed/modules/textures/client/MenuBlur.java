package com.marrybye.retromcrenewed.modules.textures.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL20;

/** Blurs what is on the screen so far. Follows box_blur.fsh and blur.json with the default blurriness of 5. */
final class MenuBlur {

    private static final int ROUNDS = 3;

    private static final String VERTEX = """
        #version 120
        varying vec2 texCoord;
        void main() {
            texCoord = gl_MultiTexCoord0.xy;
            gl_Position = gl_Vertex;
        }
        """;
    /** Samples between two pixels, which needs only half of them. */
    private static final String FRAGMENT = """
        #version 120
        uniform sampler2D InSampler;
        uniform vec2 SampleStep;
        varying vec2 texCoord;
        const float RADIUS = 5.0;
        void main() {
            vec3 blurred = vec3(0.0);
            for (int i = 0; i < 5; i++) {
                blurred += texture2D(InSampler, texCoord + SampleStep * (float(i) * 2.0 - RADIUS + 0.5)).rgb;
            }
            blurred += texture2D(InSampler, texCoord + SampleStep * RADIUS).rgb / 2.0;
            gl_FragColor = vec4(blurred / (RADIUS + 0.5), 1.0);
        }
        """;

    private static boolean failed;
    private static int program;
    private static int stepUniform;
    private static int texture;
    private static int width;
    private static int height;

    private MenuBlur() {}

    static void apply() {
        if (failed || !OpenGlHelper.shadersSupported) return;
        if (program == 0 && !create()) return;
        Minecraft minecraft = Minecraft.getMinecraft();
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDepthMask(false);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        resize(minecraft.displayWidth, minecraft.displayHeight);
        GL20.glUseProgram(program);
        for (int round = 0; round < ROUNDS; round++) {
            pass(1.0F / width, 0.0F);
            pass(0.0F, 1.0F / height);
        }
        GL20.glUseProgram(0);
        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
    }

    private static void pass(float stepX, float stepY) {
        GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height);
        GL20.glUniform2f(stepUniform, stepX, stepY);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(-1.0D, -1.0D, 0.0D, 0.0D, 0.0D);
        tessellator.addVertexWithUV(1.0D, -1.0D, 0.0D, 1.0D, 0.0D);
        tessellator.addVertexWithUV(1.0D, 1.0D, 0.0D, 1.0D, 1.0D);
        tessellator.addVertexWithUV(-1.0D, 1.0D, 0.0D, 0.0D, 1.0D);
        tessellator.draw();
    }

    private static void resize(int newWidth, int newHeight) {
        if (width == newWidth && height == newHeight) return;
        width = newWidth;
        height = newHeight;
        GL11.glCopyTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGB, 0, 0, width, height, 0);
    }

    private static boolean create() {
        int vertex = compile(GL20.GL_VERTEX_SHADER, VERTEX);
        int fragment = compile(GL20.GL_FRAGMENT_SHADER, FRAGMENT);
        int created = GL20.glCreateProgram();
        GL20.glAttachShader(created, vertex);
        GL20.glAttachShader(created, fragment);
        GL20.glLinkProgram(created);
        GL20.glDeleteShader(vertex);
        GL20.glDeleteShader(fragment);
        if (GL20.glGetProgrami(created, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
            TexturesClientModule.LOG
                .warn("The background of menus is not blurred: {}", GL20.glGetProgramInfoLog(created, 1024));
            GL20.glDeleteProgram(created);
            failed = true;
            return false;
        }
        program = created;
        stepUniform = GL20.glGetUniformLocation(program, "SampleStep");
        texture = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        return true;
    }

    private static int compile(int type, String source) {
        int shader = GL20.glCreateShader(type);
        GL20.glShaderSource(shader, source);
        GL20.glCompileShader(shader);
        return shader;
    }
}
