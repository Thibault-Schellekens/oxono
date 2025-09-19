package g63491.oxono.view.viewfx;

import g63491.oxono.model.model.PawnColor;
import javafx.scene.paint.Color;

public class PawnFX extends PieceFX{

    public PawnFX(PawnColor pawnColor) {
        super();
        topCircle.setFill((pawnColor == PawnColor.PINK) ? Color.DEEPPINK : Color.rgb(40, 40, 40));
        baseCircle.setFill(Color.BLACK);
    }
}
