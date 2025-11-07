package Servlet;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/primos")
public class Servlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Mostrar el formulario
        request.getRequestDispatcher("/index.html").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Obtener parámetro de formato (web o pdf)
        String formato = request.getParameter("formato");

        try {
            // Obtener parámetros
            int inicio = Integer.parseInt(request.getParameter("inicio"));
            int fin = Integer.parseInt(request.getParameter("fin"));

            // Validar rango
            if (inicio > fin) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "El valor de inicio no puede ser mayor que el final");
                return;
            }

            // Encontrar números primos
            List<Integer> primos = encontrarPrimosEnRango(inicio, fin);
            int cantidadPrimos = primos.size();

            // Generar respuesta según el formato solicitado
            if ("pdf".equals(formato)) {
                generarPDF(response, inicio, fin, primos, cantidadPrimos);
            } else {

                try (PrintWriter out = response.getWriter()) {
                    response.setContentType("text/html;charset=UTF-8");

                    out.println("<!DOCTYPE html>");
                    out.println("<html lang='es'>");
                    out.println("<head>");
                    out.println("<meta charset='UTF-8'>");
                    out.println("<title>Resultado - Números Primos</title>");
                    out.println("</head>");
                    out.println("<body>");
                    out.println("<h1>Números Primos en el Rango</h1>");
                    out.println("<div>");
                    out.println("<strong>Rango analizado:</strong> " + inicio + " a " + fin);
                    out.println("<br>");
                    out.println("<strong>Cantidad de números primos encontrados:</strong> " + cantidadPrimos);
                    out.println("</div>");

                    if (!primos.isEmpty()) {
                        out.println("<div>");
                        for (int i = 0; i < primos.size(); i++) {
                            out.println("<div>");
                            out.println("<div>N° " + (i + 1) + "</div>");
                            out.println("<div>" + primos.get(i) + "</div>");
                            out.println("</div>");
                        }
                        out.println("</div>");
                    } else {
                        out.println("<div>");
                        out.println("No se encontraron números primos en el rango especificado.");
                        out.println("</div>");
                    }

                    out.println("<div>");
                    out.println("<a href='primos'>Nueva Búsqueda</a>");
                    out.println("<form action='primos' method='post'>");
                    out.println("<input type='hidden' name='inicio' value='" + inicio + "'>");
                    out.println("<input type='hidden' name='fin' value='" + fin + "'>");
                    out.println("<input type='hidden' name='formato' value='pdf'>");
                    out.println("<button type='submit'>Descargar PDF</button>");
                    out.println("</form>");
                    out.println("</div>");
                    out.println("</body>");
                    out.println("</html>");
                } catch (IOException e) {
                    response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error al generar la respuesta HTML: " + e.getMessage());
                }
            }

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Los parámetros deben ser números enteros válidos");
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error al procesar la solicitud: " + e.getMessage());
        }
    }

    // Esta función obtendra los Números Primos del rango definido
    private List<Integer> encontrarPrimosEnRango(int inicio, int fin) {
        List<Integer> primos = new ArrayList<>();

        for (int numero = inicio; numero <= fin; numero++) {
            if (esPrimo(numero)) {
                primos.add(numero);
            }
        }

        return primos;
    }

    private boolean esPrimo(int numero) {
        if (numero < 2) return false;
        if (numero == 2) return true;
        if (numero % 2 == 0) return false;

        for (int i = 3; i * i <= numero; i += 2) {
            if (numero % i == 0) {
                return false;
            }
        }

        return true;
    }

    private void generarPDF(HttpServletResponse response, int inicio, int fin, List<Integer> primos, int cantidadPrimos) throws IOException {
        // Configurar respuesta para PDF
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\"numeros_primos_" + inicio + "_a_" + fin + ".pdf\"");

        // Crear documento PDF
        try (PdfWriter writer = new PdfWriter(response.getOutputStream())) {
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            // Título
            Paragraph titulo = new Paragraph("Números Primos en el Rango de " + inicio + " a " + fin)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(16);
            document.add(titulo);

            document.add(new Paragraph(" "));

            // Información del rango
            Paragraph infoRango = new Paragraph("Rango analizado: " + inicio + " a " + fin);
            document.add(infoRango);

            Paragraph infoCantidad = new Paragraph("Cantidad de números primos encontrados: " + cantidadPrimos);
            document.add(infoCantidad);

            document.add(new Paragraph(" "));

            if (!primos.isEmpty()) {
                // Crear tabla para mostrar los números primos
                Table tabla = new Table(4);
                tabla.setWidth(500);

                // Encabezados de la tabla
                tabla.addCell("N°");
                tabla.addCell("Número Primo");
                tabla.addCell("N°");
                tabla.addCell("Número Primo");

                // Datos de la Tabla
                for (int i = 0; i < primos.size(); i++) {
                    tabla.addCell(String.valueOf(i + 1));
                    tabla.addCell(String.valueOf(primos.get(i)));

                    // Si el siguiente índice existe, agregarlo en la misma fila
                    if (i + 1 < primos.size()) {
                        i++;
                        tabla.addCell(String.valueOf(i + 1));
                        tabla.addCell(String.valueOf(primos.get(i)));
                    } else {
                        // Completar con celdas vacías si es necesario
                        tabla.addCell("");
                        tabla.addCell("");
                    }
                }

                document.add(tabla);
            } else {
                Paragraph sinPrimos = new Paragraph("No se encontraron números primos en el rango especificado.")
                        .setTextAlignment(TextAlignment.CENTER)
                        .setItalic();
                document.add(sinPrimos);
            }

            // Cerrar documento
            document.close();
        } catch (IOException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error al generar el PDF: " + e.getMessage());
        }
    }
}
