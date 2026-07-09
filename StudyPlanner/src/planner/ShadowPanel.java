package planner;

import java.awt.*;
import javax.swing.JPanel;

public class ShadowPanel extends JPanel {
	private static final long serialVersionUID = 1L;
	private Color shadowColor;
    public ShadowPanel(Color shadowColor, float alphaCompositeValue) {
        this.shadowColor = shadowColor;
        setOpaque(false); 
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(shadowColor);
        g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15); 

        // รีเซ็ต alpha กลับเป็น 1f
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
    }
}
