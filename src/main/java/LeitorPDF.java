import org.apache.pdfbox.Loader;
import org.apache.pdfbox.multipdf.LayerUtility;
import org.apache.pdfbox.multipdf.Splitter;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.form.PDFormXObject;
import org.apache.pdfbox.util.Matrix;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LeitorPDF  {
    public static void main(String[] args) throws IOException {
        File pasta = new File("PDFBoletoOriginal");
        File[] arquivos = pasta.listFiles((dir, name) -> name.toLowerCase().endsWith(".pdf"));

        if (arquivos == null || arquivos.length == 0) {
            System.out.println("Nenhum PDF encontrado na pasta.");
            return;
        }

        for (File file : arquivos) {
            PDDocument doc = Loader.loadPDF(file);
            Splitter splitter = new Splitter();
            List<PDDocument> splits = splitter.split(doc);
            splits.removeFirst();
            List<DadosBoletoUnitario> boletosUnitario = extraiBoletos(splits);
            redimencionarBoleto(boletosUnitario);
        }
    }

    private static List<DadosBoletoUnitario> extraiBoletos(List<PDDocument> documentos) throws IOException {
        List<DadosBoletoUnitario> lista = new ArrayList<>();

        for (PDDocument document : documentos) {
            PositionTextStripper stripper = new PositionTextStripper();
            stripper.setStartPage(1);
            stripper.setEndPage(1);
            stripper.getText(document);
            List<PositionTextStripper.TextoComPosicao> textos = stripper.getTextos();
            Map<Integer, StringBuilder> linhas = new TreeMap<>();

            for (PositionTextStripper.TextoComPosicao t : textos) {
                int yKey = Math.round(t.y);
                linhas.putIfAbsent(yKey, new StringBuilder());
                linhas.get(yKey).append(" ").append(t.texto);
            }

            Pattern pattern = Pattern.compile("(\\d{10})\\s*UC:|UC\\s*:?\\s*(\\d{10})");
            List<DadosBoletoUnitario> boletosPagina = new ArrayList<>();

            for (Map.Entry<Integer, StringBuilder> entry : linhas.entrySet()) {
                String linha = entry.getValue().toString();
                Matcher matcher = pattern.matcher(linha);

                while (matcher.find()) {
                    String codigoUC = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
                    boletosPagina.add(new DadosBoletoUnitario(codigoUC, document, entry.getKey(), 0
                    ));
                }
            }

            boletosPagina.sort(Comparator.comparingInt(DadosBoletoUnitario::inicioBoleto));
            int contadorCodigoUC = 1;

            for (int i = 0; i < boletosPagina.size(); i++) {
                DadosBoletoUnitario atual = boletosPagina.get(i);
                int inicio = atual.inicioBoleto();
                int fim;
                String codigoUC = atual.codigoUC();

                if (i < boletosPagina.size() - 1) {
                    fim = boletosPagina.get(i + 1).inicioBoleto();
                } else {
                    int finalPagina = linhas.keySet().stream().max(Integer::compareTo).orElse(550);
                    fim = finalPagina + 15;
                }

                if(lista.stream().anyMatch(b -> b.codigoUC().equals(atual.codigoUC()))) {
                    codigoUC += "_" + contadorCodigoUC;
                    contadorCodigoUC++;
                }

                lista.add(new DadosBoletoUnitario(codigoUC, document, inicio - 10, fim - 8));
            }


        }

        return lista;
    }

    private static void redimencionarBoleto(List<DadosBoletoUnitario> boletosUnitario) throws IOException {
        for (DadosBoletoUnitario boleto : boletosUnitario) {
            PDDocument documentoOriginal = boleto.document();
            PDPage paginaOriginal = documentoOriginal.getPage(0);
            PDRectangle mediaBox = paginaOriginal.getMediaBox();

            float margemTopo = 10f;
            float margemBaixo = 10f;
            float largura = mediaBox.getWidth();
            float alturaPagina = mediaBox.getHeight();
            float yInicioCorrigido = alturaPagina - boleto.fimBoleto();
            float yFimCorrigido = alturaPagina - boleto.inicioBoleto();
            float alturaRecorte = yFimCorrigido - yInicioCorrigido;
            float alturaFinal = alturaRecorte + margemTopo + margemBaixo;

            PDDocument novoDoc = new PDDocument();
            PDRectangle novaMediaBox = new PDRectangle(largura, alturaFinal);
            PDPage novaPagina = new PDPage(novaMediaBox);
            novoDoc.addPage(novaPagina);
            LayerUtility layerUtility = new LayerUtility(novoDoc);
            PDFormXObject form = layerUtility.importPageAsForm(documentoOriginal, 0);

            try (PDPageContentStream contentStream = new PDPageContentStream(
                    novoDoc,
                    novaPagina,
                    PDPageContentStream.AppendMode.APPEND,
                    true
            )) {
                contentStream.saveGraphicsState();
                contentStream.transform(Matrix.getTranslateInstance(0, margemBaixo - yInicioCorrigido));
                contentStream.addRect(0, yInicioCorrigido, largura, alturaRecorte);
                contentStream.clip();
                contentStream.drawForm(form);
                contentStream.restoreGraphicsState();
            }

            salvarArquivoPDF(novoDoc, boleto.codigoUC());
        }
    }

    private static void salvarArquivoPDF(PDDocument document, String codigoUC) throws IOException {
        document.save("PDFBoletosSeparados\\" + codigoUC + ".pdf");
        document.close();
    }
}