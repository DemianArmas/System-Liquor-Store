package ec.edu.espe.systemliquorstore.report;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Writes page streams with the standard PDF fonts and WinAnsi text. */
public final class PdfDocument {
    private static final Charset WIN_ANSI = Charset.forName("windows-1252");

    private PdfDocument() { }

    public static byte[] write(List<byte[]> pages, int width, int height) throws IOException {
        int objectCount = 5 + pages.size() * 2;
        List<byte[]> objects = new ArrayList<>();
        objects.add(null); // PDF object IDs are one-based.
        objects.add(ascii("<< /Type /Catalog /Pages 2 0 R >>"));
        StringBuilder kids = new StringBuilder();
        for (int pageIndex = 0; pageIndex < pages.size(); pageIndex++) {
            kids.append(6 + pageIndex * 2).append(" 0 R ");
        }
        objects.add(ascii("<< /Type /Pages /Kids [" + kids + "] /Count " + pages.size() + " >>"));
        objects.add(ascii("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>"));
        objects.add(ascii("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>"));
        objects.add(ascii("<< /Type /Font /Subtype /Type1 /BaseFont /Courier /Encoding /WinAnsiEncoding >>"));

        for (int pageIndex = 0; pageIndex < pages.size(); pageIndex++) {
            int pageId = 6 + pageIndex * 2;
            int contentId = pageId + 1;
            byte[] stream = pages.get(pageIndex);
            objects.add(ascii("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + width + " " + height + "] "
                    + "/Resources << /Font << /F1 3 0 R /F2 4 0 R /F3 5 0 R >> >> /Contents " + contentId + " 0 R >>"));
            ByteArrayOutputStream contentObject = new ByteArrayOutputStream();
            contentObject.write(ascii("<< /Length " + stream.length + " >>\nstream\n"));
            contentObject.write(stream);
            contentObject.write(ascii("\nendstream"));
            objects.add(contentObject.toByteArray());
        }
        if (objects.size() != objectCount + 1) throw new IOException("No se pudo construir el PDF.");

        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        pdf.write(ascii("%PDF-1.4\n%\u00e2\u00e3\u00cf\u00d3\n"));
        long[] offsets = new long[objects.size()];
        for (int id = 1; id < objects.size(); id++) {
            offsets[id] = pdf.size();
            pdf.write(ascii(id + " 0 obj\n"));
            pdf.write(objects.get(id));
            pdf.write(ascii("\nendobj\n"));
        }
        long xrefOffset = pdf.size();
        pdf.write(ascii("xref\n0 " + objects.size() + "\n0000000000 65535 f \n"));
        for (int id = 1; id < objects.size(); id++) {
            pdf.write(ascii(String.format(Locale.US, "%010d 00000 n \n", offsets[id])));
        }
        pdf.write(ascii("trailer\n<< /Size " + objects.size() + " /Root 1 0 R >>\nstartxref\n" + xrefOffset + "\n%%EOF\n"));
        return pdf.toByteArray();
    }

    public static String escapePdf(String value) {
        StringBuilder escaped = new StringBuilder();
        for (char c : value.toCharArray()) {
            if (c == '(' || c == ')' || c == '\\') escaped.append('\\');
            if (c < 32) escaped.append(' ');
            else escaped.append(c);
        }
        return escaped.toString();
    }

    public static byte[] ascii(String value) { return value.getBytes(WIN_ANSI); }

}

