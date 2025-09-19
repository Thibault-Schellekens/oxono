package g63491.oxono.view.viewfx;

import g63491.oxono.model.model.Mark;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.paint.CycleMethod;
import javafx.scene.effect.DropShadow;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;

public abstract class PieceFX extends StackPane {
    protected Circle baseCircle;
    protected Circle topCircle;
    private int size;

    public PieceFX() {
        size = SquareFX.SIZE;

        DropShadow dropShadow = new DropShadow();
        dropShadow.setRadius(5.0);
        dropShadow.setOffsetX(3.0);
        dropShadow.setOffsetY(3.0);
        dropShadow.setColor(Color.color(0, 0, 0, 0.3));

        baseCircle = new Circle(size/2 - 5);
        LinearGradient baseGradient = new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(60, 60, 60)),
                new Stop(1, Color.rgb(40, 40, 40))
        );
        baseCircle.setFill(baseGradient);

        topCircle = new Circle(size/2 - 8);
        LinearGradient topGradient = new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(80, 80, 80)),
                new Stop(1, Color.rgb(60, 60, 60))
        );
        topCircle.setFill(topGradient);
        topCircle.setTranslateY(-3);

        getChildren().addAll(baseCircle, topCircle);
        setEffect(dropShadow);
    }

    public void setMark(Mark mark) {
        if (mark == Mark.X) {
            addMarkX();
        } else {
            addMarkO();
        }
    }

    private void addMarkX() {
        double offset = 3;

        Line shadowLine1 = new Line(25, 25, size - 25, size - 25);
        Line shadowLine2 = new Line(size - 25, 25, 25, size - 25);
        shadowLine1.setStrokeWidth(7);
        shadowLine2.setStrokeWidth(7);
        shadowLine1.setStroke(Color.rgb(50, 50, 50));
        shadowLine2.setStroke(Color.rgb(50, 50, 50));
        shadowLine1.setTranslateX(offset);
        shadowLine1.setTranslateY(offset);
        shadowLine2.setTranslateX(offset);
        shadowLine2.setTranslateY(offset);

        Line line1 = new Line(25, 25, size - 25, size - 25);
        Line line2 = new Line(size - 25, 25, 25, size - 25);
        line1.setStrokeWidth(7);
        line2.setStrokeWidth(7);
        line1.setStroke(Color.WHITE);
        line2.setStroke(Color.WHITE);

        getChildren().addAll(shadowLine1, shadowLine2, line1, line2);
    }

    private void addMarkO() {
        double offset = 3;

        Circle shadowCircle = new Circle(size/2 - 20);
        shadowCircle.setFill(Color.TRANSPARENT);
        shadowCircle.setStrokeWidth(8);
        shadowCircle.setStroke(Color.rgb(50, 50, 50));
        shadowCircle.setTranslateX(offset);
        shadowCircle.setTranslateY(offset);

        Circle circleMark = new Circle(size/2 - 20);
        circleMark.setFill(Color.TRANSPARENT);
        circleMark.setStrokeWidth(8);
        circleMark.setStroke(Color.WHITE);

        getChildren().addAll(shadowCircle, circleMark);
    }
}