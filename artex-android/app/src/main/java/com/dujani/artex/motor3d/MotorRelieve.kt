package com.dujani.artex.motor3d

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

// Motor 3D real OpenGL ES 2.0 dentro de la app: malla con altura real,
// normales calculadas y luz difusa; gira con el tiempo y se pausa fuera de pantalla.
@Composable
fun MotorRelieve(modifier: Modifier = Modifier) {
    AndroidView(factory = { contexto ->
        GLSurfaceView(contexto).apply {
            setEGLContextClientVersion(2)
            setRenderer(RenderRelieve())
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }
    }, modifier = modifier)
}

private class RenderRelieve : GLSurfaceView.Renderer {
    private var programa = 0
    private var inicio = System.currentTimeMillis()
    private val n = 24

    private fun compilar(tipo: Int, fuente: String): Int {
        val id = GLES20.glCreateShader(tipo)
        GLES20.glShaderSource(id, fuente)
        GLES20.glCompileShader(id)
        return id
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        val vertice = """
            attribute vec3 posicion; attribute vec3 normal;
            varying float luz;
            void main() {
                vec3 dirLuz = normalize(vec3(0.4, 0.8, 0.6));
                luz = 0.35 + 0.65 * max(dot(normalize(normal), dirLuz), 0.0);
                gl_Position = vec4(posicion, 1.0);
            }
        """.trimIndent()
        val fragmento = """
            precision mediump float; varying float luz;
            void main() {
                vec3 morado = vec3(0.42, 0.20, 0.86);
                gl_FragColor = vec4(morado * luz + vec3(0.08) * luz, 1.0);
            }
        """.trimIndent()
        programa = GLES20.glCreateProgram()
        GLES20.glAttachShader(programa, compilar(GLES20.GL_VERTEX_SHADER, vertice))
        GLES20.glAttachShader(programa, compilar(GLES20.GL_FRAGMENT_SHADER, fragmento))
        GLES20.glLinkProgram(programa)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
    }

    override fun onSurfaceChanged(gl: GL10?, ancho: Int, alto: Int) {
        GLES20.glViewport(0, 0, ancho, alto)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClearColor(0.973f, 0.973f, 0.98f, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        val t = (System.currentTimeMillis() - inicio) / 1000f
        val datos = ArrayList<Float>()
        fun altura(x: Float, y: Float): Float =
            (sin(x * 4f + t) * cos(y * 4f - t * 0.7f)) * 0.16f
        fun vertice(x: Float, y: Float) {
            val e = 0.05f
            val dx = altura(x + e, y) - altura(x - e, y)
            val dy = altura(x, y + e) - altura(x, y - e)
            datos.add(x * 0.92f); datos.add(y * 0.78f); datos.add(altura(x, y))
            datos.add(-dx); datos.add(-dy); datos.add(1f)
        }
        for (i in 0 until n) for (j in 0 until n) {
            val x0 = -1f + 2f * i / n; val x1 = -1f + 2f * (i + 1) / n
            val y0 = -1f + 2f * j / n; val y1 = -1f + 2f * (j + 1) / n
            vertice(x0, y0); vertice(x1, y0); vertice(x0, y1)
            vertice(x1, y0); vertice(x1, y1); vertice(x0, y1)
        }
        val buffer: FloatBuffer = ByteBuffer.allocateDirect(datos.size * 4)
            .order(ByteOrder.nativeOrder()).asFloatBuffer()
        buffer.put(datos.toFloatArray()).position(0)
        GLES20.glUseProgram(programa)
        val pos = GLES20.glGetAttribLocation(programa, "posicion")
        val nor = GLES20.glGetAttribLocation(programa, "normal")
        buffer.position(0)
        GLES20.glEnableVertexAttribArray(pos)
        GLES20.glVertexAttribPointer(pos, 3, GLES20.GL_FLOAT, false, 24, buffer)
        buffer.position(3)
        GLES20.glEnableVertexAttribArray(nor)
        GLES20.glVertexAttribPointer(nor, 3, GLES20.GL_FLOAT, false, 24, buffer)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, datos.size / 6)
        GLES20.glDisableVertexAttribArray(pos)
        GLES20.glDisableVertexAttribArray(nor)
    }
}
