import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

class PositionTextStripper extends PDFTextStripper {

    static class TextoComPosicao {
        String texto;
        float y;

        TextoComPosicao(String texto, float y) {
            this.texto = texto;
            this.y = y;
        }
    }

    List<TextoComPosicao> textos = new ArrayList<>();

    public PositionTextStripper() throws IOException {
        super();
    }

    @Override
    protected void writeString(String string, List<TextPosition> textPositions) {
        float y = textPositions.get(0).getYDirAdj();
        textos.add(new TextoComPosicao(string, y));
    }

    public List<TextoComPosicao> getTextos() {
        return textos;
    }
}