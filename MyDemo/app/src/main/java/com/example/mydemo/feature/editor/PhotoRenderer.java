package com.example.mydemo.feature.editor;

import static android.opengl.GLES20.GL_COLOR_BUFFER_BIT;
import static android.opengl.GLES20.GL_FLOAT;
import static android.opengl.GLES20.GL_LINEAR;
import static android.opengl.GLES20.GL_TEXTURE0;
import static android.opengl.GLES20.GL_TEXTURE_2D;
import static android.opengl.GLES20.GL_TRIANGLE_STRIP;
import static android.opengl.GLES20.glActiveTexture;
import static android.opengl.GLES20.glAttachShader;
import static android.opengl.GLES20.glBindTexture;
import static android.opengl.GLES20.glClear;
import static android.opengl.GLES20.glClearColor;
import static android.opengl.GLES20.glDeleteTextures;
import static android.opengl.GLES20.glDrawArrays;
import static android.opengl.GLES20.glEnableVertexAttribArray;
import static android.opengl.GLES20.glGetAttribLocation;
import static android.opengl.GLES20.glGetUniformLocation;
import static android.opengl.GLES20.glLinkProgram;
import static android.opengl.GLES20.glShaderSource;
import static android.opengl.GLES20.glUniformMatrix4fv;
import static android.opengl.GLES20.glUniform1i;
import static android.opengl.GLES20.glUseProgram;
import static android.opengl.GLES20.glVertexAttribPointer;

import android.graphics.Bitmap;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import android.opengl.Matrix;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/**
 * Minimal OpenGL renderer that draws the selected Bitmap texture with scale + translation support.
 */
public class PhotoRenderer implements GLSurfaceView.Renderer {

    private static final float[] VERTICES = {
            -1f, 1f, 0f, 0f,
            -1f, -1f, 0f, 1f,
            1f, 1f, 1f, 0f,
            1f, -1f, 1f, 1f
    };
    private static final int STRIDE = 4 * 4;

    private final FloatBuffer vertexBuffer;
    private final float[] transformMatrix = new float[16];

    private Bitmap pendingBitmap;
    private int textureId = -1;
    private int program;
    private int positionHandle;
    private int texCoordHandle;
    private int matrixHandle;

    private int viewWidth;
    private int viewHeight;
    private int bitmapWidth;
    private int bitmapHeight;

    private float currentScale = 1f;
    private float offsetX;
    private float offsetY;

    public PhotoRenderer() {
        vertexBuffer = ByteBuffer.allocateDirect(VERTICES.length * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        vertexBuffer.put(VERTICES);
        vertexBuffer.position(0);
        Matrix.setIdentityM(transformMatrix, 0);
    }

    public synchronized void setBitmap(@Nullable Bitmap bitmap) {
        pendingBitmap = bitmap;
        if (bitmap != null) {
            bitmapWidth = bitmap.getWidth();
            bitmapHeight = bitmap.getHeight();
        }
    }

    public synchronized void updateTransform(float scale, float translationX, float translationY) {
        currentScale = scale;
        offsetX = translationX;
        offsetY = translationY;
        updateMatrix();
    }

    public synchronized void updateViewport(int width, int height) {
        viewWidth = width;
        viewHeight = height;
        updateMatrix();
    }

    private void updateMatrix() {
        Matrix.setIdentityM(transformMatrix, 0);
        if (viewWidth == 0 || viewHeight == 0 || bitmapWidth == 0 || bitmapHeight == 0) {
            return;
        }
        float scaledWidth = bitmapWidth * currentScale;
        float scaledHeight = bitmapHeight * currentScale;
        float scaleX = scaledWidth / viewWidth;
        float scaleY = scaledHeight / viewHeight;
        float translateX = (2f * offsetX) / viewWidth;
        float translateY = (-2f * offsetY) / viewHeight;
        Matrix.translateM(transformMatrix, 0, translateX, translateY, 0f);
        Matrix.scaleM(transformMatrix, 0, scaleX, scaleY, 1f);
    }

    @Override
    public void onSurfaceCreated(@NonNull javax.microedition.khronos.opengles.GL10 gl, javax.microedition.khronos.egl.EGLConfig config) {
        glClearColor(0f, 0f, 0f, 1f);
        program = createProgram();
        positionHandle = glGetAttribLocation(program, "aPosition");
        texCoordHandle = glGetAttribLocation(program, "aTexCoord");
        matrixHandle = glGetUniformLocation(program, "uMatrix");
    }

    @Override
    public void onSurfaceChanged(@NonNull javax.microedition.khronos.opengles.GL10 gl, int width, int height) {
        GLES20.glViewport(0, 0, width, height);
        updateViewport(width, height);
    }

    @Override
    public void onDrawFrame(@NonNull javax.microedition.khronos.opengles.GL10 gl) {
        glClear(GL_COLOR_BUFFER_BIT);
        ensureTexture();
        if (textureId == -1 || program == 0) {
            return;
        }
        glUseProgram(program);
        vertexBuffer.position(0);
        glVertexAttribPointer(positionHandle, 2, GL_FLOAT, false, STRIDE, vertexBuffer);
        glEnableVertexAttribArray(positionHandle);
        vertexBuffer.position(2);
        glVertexAttribPointer(texCoordHandle, 2, GL_FLOAT, false, STRIDE, vertexBuffer);
        glEnableVertexAttribArray(texCoordHandle);
        glUniformMatrix4fv(matrixHandle, 1, false, transformMatrix, 0);
        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D, textureId);
        int textureUniform = glGetUniformLocation(program, "uTexture");
        glUniform1i(textureUniform, 0);
        glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
    }

    private void ensureTexture() {
        Bitmap bitmap;
        synchronized (this) {
            bitmap = pendingBitmap;
            pendingBitmap = null;
        }
        if (bitmap == null) {
            return;
        }
        if (textureId == -1) {
            int[] ids = new int[1];
            GLES20.glGenTextures(1, ids, 0);
            textureId = ids[0];
        }
        glBindTexture(GL_TEXTURE_2D, textureId);
        GLES20.glTexParameteri(GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        GLES20.glTexParameteri(GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        GLES20.glTexParameteri(GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        GLUtils.texImage2D(GL_TEXTURE_2D, 0, bitmap, 0);
    }

    private int createProgram() {
        int vertexShader = loadShader(GLES20.GL_VERTEX_SHADER,
                "attribute vec4 aPosition;\n" +
                        "attribute vec2 aTexCoord;\n" +
                        "uniform mat4 uMatrix;\n" +
                        "varying vec2 vTexCoord;\n" +
                        "void main() {\n" +
                        "  gl_Position = uMatrix * aPosition;\n" +
                        "  vTexCoord = aTexCoord;\n" +
                        "}");
        int fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER,
                "precision mediump float;\n" +
                        "varying vec2 vTexCoord;\n" +
                        "uniform sampler2D uTexture;\n" +
                        "void main() {\n" +
                        "  gl_FragColor = texture2D(uTexture, vTexCoord);\n" +
                        "}");
        int programId = GLES20.glCreateProgram();
        glAttachShader(programId, vertexShader);
        glAttachShader(programId, fragmentShader);
        glLinkProgram(programId);
        return programId;
    }

    private int loadShader(int type, String source) {
        int shader = GLES20.glCreateShader(type);
        glShaderSource(shader, source);
        GLES20.glCompileShader(shader);
        return shader;
    }

    public void release() {
        if (textureId != -1) {
            glDeleteTextures(1, new int[]{textureId}, 0);
            textureId = -1;
        }
        if (pendingBitmap != null) {
            pendingBitmap.recycle();
            pendingBitmap = null;
        }
    }
}
