import org.apache.pdfbox.pdmodel.PDDocument;

public record DadosBoletoUnitario(
        String codigoUC,
        PDDocument document,
        int inicioBoleto,
        int fimBoleto
) {}
