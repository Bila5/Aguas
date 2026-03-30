package mz.co.ndimande.controller;

import com.itextpdf.text.pdf.draw.LineSeparator;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import lombok.RequiredArgsConstructor;
import mz.co.ndimande.entity.Cliente;
import mz.co.ndimande.entity.Factura;
import mz.co.ndimande.service.ClienteService;
import mz.co.ndimande.service.FacturaService;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.io.ByteArrayOutputStream;
import java.util.List;

@Controller
@RequestMapping("/facturas")
@RequiredArgsConstructor
public class FacturaController {

    private final ClienteService clienteService;
    private final FacturaService facturaService;

    @GetMapping
    public String pesquisar(@RequestParam(required = false) String q, Model model) {
        if (q != null && !q.isBlank()) {
            model.addAttribute("clientes", clienteService.buscar(q.trim()));
            model.addAttribute("pesquisa", q);
        }
        return "facturas/pesquisar";
    }

    @GetMapping("/cliente/{clienteId}")
    public String listarPorCliente(@PathVariable Long clienteId, Model model) {
        Cliente c = clienteService.buscarPorId(clienteId);
        List<Factura> facturas = facturaService.listarPorCliente(c);
        model.addAttribute("cliente",  c);
        model.addAttribute("facturas", facturas);
        model.addAttribute("totalDivida", facturaService.totalDividaCliente(c));
        return "facturas/lista";
    }

    @GetMapping("/{id}")
    public String verFactura(@PathVariable Long id, Model model) {
        Factura f = facturaService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Factura não encontrada"));
        model.addAttribute("factura", f);
        return "facturas/detalhe";
    }

    /** Exportar factura para PDF */
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> exportarPdf(@PathVariable Long id) throws Exception {
        Factura f = facturaService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Factura não encontrada"));

        byte[] pdf = gerarPdf(f);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("factura-" + f.getNumeroFactura().replace("/", "-") + ".pdf")
                .build());

        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }

    // ── Geração de PDF com iText ──────────────────────────────────────────────
    private byte[] gerarPdf(Factura f) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A5);
        PdfWriter.getInstance(doc, out);
        doc.open();

        // Fontes
        Font titleFont   = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD);
        Font headerFont  = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);
        Font normalFont  = new Font(Font.FontFamily.HELVETICA, 9);
        Font smallFont   = new Font(Font.FontFamily.HELVETICA, 8);
        Font boldSmall   = new Font(Font.FontFamily.HELVETICA, 8, Font.BOLD);

        // Título
        Paragraph titulo = new Paragraph("ÁGUAS NDIMANDE", titleFont);
        titulo.setAlignment(Element.ALIGN_CENTER);
        doc.add(titulo);

        Paragraph sub = new Paragraph("Factura de Água", headerFont);
        sub.setAlignment(Element.ALIGN_CENTER);
        doc.add(sub);
        doc.add(Chunk.NEWLINE);

        // Linha separadora
        doc.add(new LineSeparator());
        doc.add(Chunk.NEWLINE);

        // Info cliente
        Cliente c = f.getCliente();
        PdfPTable infoTable = new PdfPTable(2);
        infoTable.setWidthPercentage(100);
        infoTable.setWidths(new float[]{1.5f, 1f});

        addCell(infoTable, "Nome do Cliente: " + c.getNome(),        normalFont, false);
        addCell(infoTable, "Factura nº: " + f.getNumeroFactura(),    boldSmall,  false);
        addCell(infoTable, "Código: " + c.getCodigoCliente(),         normalFont, false);
        addCell(infoTable, "Mês: " + f.getNomeMes() + "/" + f.getAnoReferencia(), normalFont, false);
        doc.add(infoTable);
        doc.add(Chunk.NEWLINE);

        // Tabela de consumo
        PdfPTable tabela = new PdfPTable(8);
        tabela.setWidthPercentage(100);
        tabela.setWidths(new float[]{0.5f, 1f, 1f, 0.8f, 1f, 1f, 1f, 1f});

        String[] headers = {"Nº", "Leit. Ant.", "Leit. Act.", "Consumo", "Valor", "Dívida", "Multa", "Total"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, boldSmall));
            cell.setBackgroundColor(new BaseColor(0, 121, 107));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(4);
            cell.setPhrase(new Phrase(h, new Font(Font.FontFamily.HELVETICA, 8, Font.BOLD, BaseColor.WHITE)));
            tabela.addCell(cell);
        }

        // Valores
        String[] valores = {
            "1",
            f.getLeitura() != null ? String.valueOf(f.getLeitura().getLeituraAnterior()) : "—",
            f.getLeitura() != null ? String.valueOf(f.getLeitura().getLeituraAtual())    : "—",
            f.getLeitura() != null ? f.getLeitura().getConsumo() + " m³"                : "—",
            String.format("%.2f", f.getValorConsumo()),
            String.format("%.2f", f.getDividaAnterior()),
            String.format("%.2f", f.getMulta()),
            String.format("%.2f", f.getValorTotal())
        };
        for (String v : valores) {
            PdfPCell cell = new PdfPCell(new Phrase(v, smallFont));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(4);
            tabela.addCell(cell);
        }
        doc.add(tabela);
        doc.add(Chunk.NEWLINE);

        // Condições
        Paragraph condicoes = new Paragraph(
            "Condições: O Cliente Deverá Pagar Mensalmente um Valor de 300 MTN por mês mesmo " +
            "quando não consome água. Nos 300 MTN o cliente tem direito a 6m³ e depois do consumo " +
            "mínimo paga 50 MTN por cada m³ adicional. O pagamento deve ser feito entre os dias 20 " +
            "do mês do consumo até dia 10 do mês seguinte. Não pagamento atempado implica multa de 20%.",
            smallFont);
        condicoes.setAlignment(Element.ALIGN_JUSTIFIED);
        doc.add(condicoes);
        doc.add(Chunk.NEWLINE);

        // Pagamento
        Paragraph pagInfo = new Paragraph(
            "Pagamento via: BCI NIB 0008.0000.2174478210-1.80 | BIM 102920396\n" +
            "Conta Móvel: 843882360 | WhatsApp: 843882360 / 845527409",
            smallFont);
        pagInfo.setAlignment(Element.ALIGN_JUSTIFIED);
        doc.add(pagInfo);
        doc.add(Chunk.NEWLINE);

        // Rodapé
        String hoje = java.time.LocalDate.now().toString();
        Paragraph rodape = new Paragraph("Maputo, " + hoje, normalFont);
        rodape.setAlignment(Element.ALIGN_RIGHT);
        doc.add(rodape);

        doc.close();
        return out.toByteArray();
    }

    private void addCell(PdfPTable t, String text, Font font, boolean shaded) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(3);
        if (shaded) cell.setBackgroundColor(new BaseColor(240, 240, 240));
        t.addCell(cell);
    }
}
