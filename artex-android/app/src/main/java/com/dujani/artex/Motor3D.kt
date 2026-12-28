package com.dujani.artex

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Motor 3D real dentro de la aplicación: OpenGL ES 2.0 (plataforma Android, ARM64),
 * malla con altura real, normales calculadas, luz difusa + especular, cámara con
 * perspectiva, rotación con el dedo y vuelta a la vista inicial. Relieve por
 * geometría y por luz, no imagen plana.
 */
class Vista3D(ctx: Context) : GLSurfaceView(ctx) {
    val render = RenderRelieve()
    init {
        setEGLContextClientVersion(2)
        setRenderer(render)
        renderMode = RENDERMODE_WHEN_DIRTY
    }
    fun girar(dx: Float, dy: Float) { render.giroY += dx * 0.4f; render.giroX = (render.giroX + dy * 0.4f).coerceIn(-70f, 70f); requestRender() }
    fun vistaInicial() { render.giroX = -28f; render.giroY = 24f; requestRender() }
}

class RenderRelieve : GLSurfaceView.Renderer {
    @Volatile var giroX = -28f
    @Volatile var giroY = 24f
    private var programa = 0
    private var vertices: FloatBuffer? = null
    private var normales: FloatBuffer? = null
    private var n = 0
    private val mvp = FloatArray(16); private val modelo = FloatArray(16)
    private val vista = FloatArray(16); private val proy = FloatArray(16); private val tmp = FloatArray(16)

    private val vs = """
        attribute vec3 aPos; attribute vec3 aNor;
        uniform mat4 uMVP; uniform mat4 uModelo;
        varying vec3 vNor; varying vec3 vPos;
        void main(){ vNor = mat3(uModelo) * aNor; vec4 p = uModelo * vec4(aPos,1.0); vPos = p.xyz;
          gl_Position = uMVP * vec4(aPos,1.0); }"""
    private val fs = """
        precision mediump float;
        varying vec3 vNor; varying vec3 vPos;
        void main(){
          vec3 N = normalize(vNor);
          vec3 L = normalize(vec3(0.55, 0.85, 0.65));
          vec3 V = normalize(vec3(0.0, 0.0, 6.0) - vPos);
          vec3 H = normalize(L + V);
          float dif = max(dot(N, L), 0.0);
          float esp = pow(max(dot(N, H), 0.0), 42.0) * 0.55;
          float altura = clamp(vPos.y * 0.5 + 0.5, 0.0, 1.0);
          vec3 bajo = vec3(0.16, 0.05, 0.38);   // morado profundo medido de la referencia
          vec3 alto = vec3(0.62, 0.42, 1.00);   // morado claro de relieve
          vec3 base = mix(bajo, alto, altura);
          vec3 color = base * (0.32 + 0.85 * dif) + vec3(esp);
          gl_FragColor = vec4(color, 1.0); }"""

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.973f, 0.969f, 0.980f, 1f) // #F8F7FA fondo aprobado
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        programa = enlazar(compilar(GLES20.GL_VERTEX_SHADER, vs), compilar(GLES20.GL_FRAGMENT_SHADER, fs))
        construirMalla()
    }

    override fun onSurfaceChanged(gl: GL10?, w: Int, h: Int) {
        GLES20.glViewport(0, 0, w, h)
        Matrix.perspectiveM(proy, 0, 42f, w.toFloat() / h.coerceAtLeast(1), 0.1f, 30f)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        Matrix.setLookAtM(vista, 0, 0f, 1.4f, 6.2f, 0f, 0f, 0f, 0f, 1f, 0f)
        Matrix.setIdentityM(modelo, 0)
        Matrix.rotateM(modelo, 0, giroX, 1f, 0f, 0f)
        Matrix.rotateM(modelo, 0, giroY, 0f, 1f, 0f)
        Matrix.multiplyMM(tmp, 0, vista, 0, modelo, 0)
        Matrix.multiplyMM(mvp, 0, proy, 0, tmp, 0)
        GLES20.glUseProgram(programa)
        val aPos = GLES20.glGetAttribLocation(programa, "aPos")
        val aNor = GLES20.glGetAttribLocation(programa, "aNor")
        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(programa, "uMVP"), 1, false, mvp, 0)
        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(programa, "uModelo"), 1, false, modelo, 0)
        GLES20.glEnableVertexAttribArray(aPos); GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 0, vertices)
        GLES20.glEnableVertexAttribArray(aNor); GLES20.glVertexAttribPointer(aNor, 3, GLES20.GL_FLOAT, false, 0, normales)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, n)
        GLES20.glDisableVertexAttribArray(aPos); GLES20.glDisableVertexAttribArray(aNor)
    }

    /** Superficie con altura real: suma de gaussianas (grafo de activos / relieve del Panel). */
    private fun altura(x: Float, z: Float): Float {
        fun g(cx: Float, cz: Float, a: Float, s: Float): Float {
            val dx = x - cx; val dz = z - cz
            return a * kotlin.math.exp(-(dx * dx + dz * dz) / s)
        }
        return g(-0.9f, -0.5f, 1.05f, 0.55f) + g(0.75f, 0.55f, 0.85f, 0.45f) +
            g(0.15f, -1.0f, 0.55f, 0.35f) + 0.16f * sin(x * 2.4f) * cos(z * 2.1f) - 0.55f
    }

    private fun construirMalla() {
        val pasos = 44; val ext = 1.9f
        val pos = mutableListOf<Float>(); val nor = mutableListOf<Float>()
        fun punto(i: Int, j: Int): FloatArray {
            val x = -ext + 2 * ext * i / pasos; val z = -ext + 2 * ext * j / pasos
            return floatArrayOf(x, altura(x, z), z)
        }
        fun normal(p: FloatArray): FloatArray {
            val e = 0.03f
            val dx = altura(p[0] + e, p[2]) - altura(p[0] - e, p[2])
            val dz = altura(p[0], p[2] + e) - altura(p[0], p[2] - e)
            val nx = -dx / (2 * e); val nz = -dz / (2 * e)
            val l = sqrt(nx * nx + 1f + nz * nz)
            return floatArrayOf(nx / l, 1f / l, nz / l)
        }
        fun vert(p: FloatArray) { pos.addAll(p.toList()); nor.addAll(normal(p).toList()) }
        for (i in 0 until pasos) for (j in 0 until pasos) {
            val a = punto(i, j); val b = punto(i + 1, j); val c = punto(i, j + 1); val d = punto(i + 1, j + 1)
            vert(a); vert(c); vert(b); vert(b); vert(c); vert(d)
        }
        n = pos.size / 3
        vertices = buffer(pos); normales = buffer(nor)
    }

    private fun buffer(datos: List<Float>): FloatBuffer =
        ByteBuffer.allocateDirect(datos.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
            .apply { put(datos.toFloatArray()); position(0) }

    private fun compilar(tipo: Int, fuente: String): Int {
        val s = GLES20.glCreateShader(tipo)
        GLES20.glShaderSource(s, fuente); GLES20.glCompileShader(s)
        val ok = IntArray(1); GLES20.glGetShaderiv(s, GLES20.GL_COMPILE_STATUS, ok, 0)
        check(ok[0] != 0) { GLES20.glGetShaderInfoLog(s) }
        return s
    }

    private fun enlazar(v: Int, f: Int): Int {
        val p = GLES20.glCreateProgram()
        GLES20.glAttachShader(p, v); GLES20.glAttachShader(p, f); GLES20.glLinkProgram(p)
        val ok = IntArray(1); GLES20.glGetProgramiv(p, GLES20.GL_LINK_STATUS, ok, 0)
        check(ok[0] != 0) { GLES20.glGetProgramInfoLog(p) }
        return p
    }
}
