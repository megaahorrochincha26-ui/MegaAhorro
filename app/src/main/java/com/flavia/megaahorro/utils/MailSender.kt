package com.flavia.megaahorro.utils

import java.util.Properties
import javax.mail.Authenticator
import javax.mail.Message
import javax.mail.PasswordAuthentication
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

object MailSender {

    private const val SENDER_EMAIL = "johantrillo@gmail.com"
    private const val SENDER_PASSWORD = "vjamvidptetfrrkt"
    private const val ADMIN_EMAIL_RECEIVER = "megaahorrochincha26@gmail.com"

    fun sendStockAlert(
        producto: String,
        codigo: String,
        categoria: String,
        proveedor: String,
        stock: Int,
        stockMinimo: Int,
        callback: (Boolean, String) -> Unit
    ) {
        Thread {
            try {
                val props = Properties().apply {
                    put("mail.smtp.host", "smtp.gmail.com")
                    put("mail.smtp.socketFactory.port", "465")
                    put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory")
                    put("mail.smtp.auth", "true")
                    put("mail.smtp.port", "465")
                }

                val session = Session.getInstance(props, object : Authenticator() {
                    override fun getPasswordAuthentication() = PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD)
                })

                val message = MimeMessage(session)
                message.setFrom(InternetAddress(SENDER_EMAIL, "MegaAhorro System"))
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(ADMIN_EMAIL_RECEIVER))

                val esAgotado = stock == 0
                val colorAlerta = if (esAgotado) "#E63946" else "#F57F17"
                val tituloAlerta = if (esAgotado) "¡PRODUCTO AGOTADO!" else "ALERTA DE STOCK BAJO"
                
                // Color azul profesional para el botón
                val blueColor = "#1A73E8"
                val deepLink = "https://megaahorro.com/alertas"

                message.subject = "${if(esAgotado) "❌" else "⚠️"} $tituloAlerta: $producto"

                val htmlContent = """
                    <div style="font-family: sans-serif; max-width: 600px; margin: auto; border: 1px solid #eee; border-radius: 15px; overflow: hidden; background-color: #ffffff; box-shadow: 0 4px 12px rgba(0,0,0,0.1);">
                        <div style="background-color: $colorAlerta; padding: 25px; text-align: center; color: white;">
                            <h1 style="margin: 0; font-size: 24px; letter-spacing: 1px;">$tituloAlerta</h1>
                            <p style="margin: 10px 0 0; opacity: 0.9;">Gestión de Inventario MegaAhorro</p>
                        </div>
                        
                        <div style="padding: 30px;">
                            <h2 style="color: #333333; margin-top: 0; font-size: 18px; border-bottom: 2px solid #f4f4f4; padding-bottom: 10px;">Detalles del Producto</h2>
                            
                            <table style="width: 100%; border-collapse: collapse; margin: 20px 0;">
                                <tr>
                                    <td style="padding: 10px; font-weight: bold; color: #666; width: 35%;">Nombre:</td>
                                    <td style="padding: 10px; color: #333;">$producto</td>
                                </tr>
                                <tr style="background-color: #f9f9f9;">
                                    <td style="padding: 10px; font-weight: bold; color: #666;">Código:</td>
                                    <td style="padding: 10px; color: #333;">$codigo</td>
                                </tr>
                                <tr>
                                    <td style="padding: 10px; font-weight: bold; color: #666;">Categoría:</td>
                                    <td style="padding: 10px; color: #333;">$categoria</td>
                                </tr>
                                <tr style="background-color: #f9f9f9;">
                                    <td style="padding: 10px; font-weight: bold; color: #666;">Proveedor:</td>
                                    <td style="padding: 10px; color: #333;">$proveedor</td>
                                </tr>
                            </table>

                            <div style="background-color: #f8f9fa; border-radius: 10px; padding: 20px; text-align: center; margin: 25px 0; border: 1px dashed $colorAlerta;">
                                <table style="width: 100%;">
                                    <tr>
                                        <td style="width: 50%; text-align: center;">
                                            <div style="font-size: 12px; color: #666; text-transform: uppercase; margin-bottom: 5px;">Stock Actual</div>
                                            <div style="font-size: 32px; font-weight: bold; color: $colorAlerta;">$stock</div>
                                        </td>
                                        <td style="width: 50%; text-align: center; border-left: 1px solid #ddd;">
                                            <div style="font-size: 12px; color: #666; text-transform: uppercase; margin-bottom: 5px;">Mínimo</div>
                                            <div style="font-size: 32px; font-weight: bold; color: #333333;">$stockMinimo</div>
                                        </td>
                                    </tr>
                                </table>
                            </div>

                            <p style="color: #666; font-size: 14px; line-height: 1.6; text-align: center; font-style: italic;">
                                "Este producto ha alcanzado su límite de seguridad. Se recomienda realizar una orden de reposición inmediata."
                            </p>
                            
                            <div style="text-align: center; margin-top: 30px;">
                                <a href="$deepLink" style="background-color: $blueColor; color: white; padding: 14px 30px; text-decoration: none; border-radius: 10px; font-weight: bold; font-size: 16px; display: inline-block;">Ver en Inventario</a>
                            </div>
                        </div>

                        <div style="background-color: #f4f4f4; padding: 20px; text-align: center; font-size: 11px; color: #999999;">
                            MegaAhorro Chincha - Sistema de Alertas Automáticas<br>
                            &copy; 2024 Todos los derechos reservados.
                        </div>
                    </div>
                """.trimIndent()

                message.setContent(htmlContent, "text/html; charset=utf-8")
                Transport.send(message)
                callback(true, "Correo enviado")
            } catch (e: Exception) {
                callback(false, e.message ?: "Error")
            }
        }.start()
    }
}
