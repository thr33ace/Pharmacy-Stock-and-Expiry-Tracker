import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

public final class Icons {
    private Icons() {}

    public static Icon get(String name, int size, Color color) {
        return new Icon() {
            public int getIconWidth() { return size; }
            public int getIconHeight() { return size; }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(size / 9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                double s = size;
                switch (name) {
                    case "dashboard":
                        g2.draw(new RoundRectangle2D.Double(s*.12,s*.12,s*.32,s*.32,2,2));
                        g2.draw(new RoundRectangle2D.Double(s*.56,s*.12,s*.32,s*.32,2,2));
                        g2.draw(new RoundRectangle2D.Double(s*.12,s*.56,s*.32,s*.32,2,2));
                        g2.draw(new RoundRectangle2D.Double(s*.56,s*.56,s*.32,s*.32,2,2));
                        break;
                    case "stock": case "box":
                        g2.draw(new RoundRectangle2D.Double(s*.14,s*.24,s*.72,s*.6,2,2));
                        g2.drawLine((int)(s*.14),(int)(s*.44),(int)(s*.86),(int)(s*.44));
                        g2.drawLine((int)(s*.5),(int)(s*.24),(int)(s*.5),(int)(s*.44));
                        break;
                    case "dispense": case "pill":
                        g2.rotate(Math.PI/4, s/2, s/2);
                        g2.draw(new RoundRectangle2D.Double(s*.2,s*.34,s*.6,s*.32,s*.32,s*.32));
                        g2.drawLine((int)(s*.5),(int)(s*.34),(int)(s*.5),(int)(s*.66));
                        break;
                    case "alerts":
                        g2.draw(new Arc2D.Double(s*.2,s*.16,s*.6,s*.6,0,180,Arc2D.OPEN));
                        g2.drawLine((int)(s*.2),(int)(s*.46),(int)(s*.16),(int)(s*.72));
                        g2.drawLine((int)(s*.8),(int)(s*.46),(int)(s*.84),(int)(s*.72));
                        g2.drawLine((int)(s*.16),(int)(s*.72),(int)(s*.84),(int)(s*.72));
                        g2.draw(new Arc2D.Double(s*.4,s*.74,s*.2,s*.16,180,180,Arc2D.OPEN));
                        break;
                    case "history": case "clock":
                        g2.draw(new Ellipse2D.Double(s*.14,s*.14,s*.72,s*.72));
                        g2.drawLine((int)(s*.5),(int)(s*.5),(int)(s*.5),(int)(s*.28));
                        g2.drawLine((int)(s*.5),(int)(s*.5),(int)(s*.68),(int)(s*.6));
                        break;
                    case "refresh":
                        g2.draw(new Arc2D.Double(s*.16,s*.16,s*.68,s*.68,30,290,Arc2D.OPEN));
                        g2.drawLine((int)(s*.78),(int)(s*.14),(int)(s*.8),(int)(s*.34));
                        g2.drawLine((int)(s*.8),(int)(s*.34),(int)(s*.6),(int)(s*.32));
                        break;
                    case "sun":
                        g2.draw(new Ellipse2D.Double(s*.3,s*.3,s*.4,s*.4));
                        for (int i=0;i<8;i++){double a=i*Math.PI/4;
                            g2.drawLine((int)(s*.5+Math.cos(a)*s*.34),(int)(s*.5+Math.sin(a)*s*.34),
                                    (int)(s*.5+Math.cos(a)*s*.44),(int)(s*.5+Math.sin(a)*s*.44));}
                        break;
                    case "moon":
                        g2.draw(new Arc2D.Double(s*.18,s*.14,s*.66,s*.7,60,250,Arc2D.OPEN));
                        g2.drawLine((int)(s*.62),(int)(s*.16),(int)(s*.72),(int)(s*.3));
                        break;
                    case "backup": case "export":
                        g2.drawLine((int)(s*.5),(int)(s*.14),(int)(s*.5),(int)(s*.56));
                        g2.drawLine((int)(s*.32),(int)(s*.4),(int)(s*.5),(int)(s*.58));
                        g2.drawLine((int)(s*.68),(int)(s*.4),(int)(s*.5),(int)(s*.58));
                        g2.draw(new Arc2D.Double(s*.16,s*.4,s*.68,s*.46,180,180,Arc2D.OPEN));
                        break;
                    case "restore":
                        g2.drawLine((int)(s*.5),(int)(s*.58),(int)(s*.5),(int)(s*.16));
                        g2.drawLine((int)(s*.32),(int)(s*.32),(int)(s*.5),(int)(s*.14));
                        g2.drawLine((int)(s*.68),(int)(s*.32),(int)(s*.5),(int)(s*.14));
                        g2.draw(new Arc2D.Double(s*.16,s*.4,s*.68,s*.46,180,180,Arc2D.OPEN));
                        break;
                    case "key":
                        g2.draw(new Ellipse2D.Double(s*.14,s*.3,s*.36,s*.36));
                        g2.drawLine((int)(s*.5),(int)(s*.48),(int)(s*.86),(int)(s*.48));
                        g2.drawLine((int)(s*.72),(int)(s*.48),(int)(s*.72),(int)(s*.64));
                        g2.drawLine((int)(s*.86),(int)(s*.48),(int)(s*.86),(int)(s*.62));
                        break;
                    case "add":
                        g2.drawLine((int)(s*.5),(int)(s*.2),(int)(s*.5),(int)(s*.8));
                        g2.drawLine((int)(s*.2),(int)(s*.5),(int)(s*.8),(int)(s*.5));
                        break;
                    case "edit":
                        g2.drawLine((int)(s*.2),(int)(s*.8),(int)(s*.26),(int)(s*.6));
                        g2.drawLine((int)(s*.26),(int)(s*.6),(int)(s*.66),(int)(s*.2));
                        g2.drawLine((int)(s*.66),(int)(s*.2),(int)(s*.8),(int)(s*.34));
                        g2.drawLine((int)(s*.8),(int)(s*.34),(int)(s*.4),(int)(s*.74));
                        g2.drawLine((int)(s*.4),(int)(s*.74),(int)(s*.2),(int)(s*.8));
                        break;
                    case "delete":
                        g2.drawLine((int)(s*.2),(int)(s*.26),(int)(s*.8),(int)(s*.26));
                        g2.drawLine((int)(s*.38),(int)(s*.26),(int)(s*.38),(int)(s*.16));
                        g2.drawLine((int)(s*.62),(int)(s*.26),(int)(s*.62),(int)(s*.16));
                        g2.draw(new RoundRectangle2D.Double(s*.26,s*.26,s*.48,s*.58,2,2));
                        break;
                    case "search":
                        g2.draw(new Ellipse2D.Double(s*.16,s*.16,s*.46,s*.46));
                        g2.drawLine((int)(s*.56),(int)(s*.56),(int)(s*.82),(int)(s*.82));
                        break;
                    case "user":
                        g2.draw(new Ellipse2D.Double(s*.32,s*.14,s*.36,s*.36));
                        g2.draw(new Arc2D.Double(s*.18,s*.5,s*.64,s*.5,0,180,Arc2D.OPEN));
                        break;
                    case "lock":
                        g2.draw(new RoundRectangle2D.Double(s*.22,s*.44,s*.56,s*.4,2,2));
                        g2.draw(new Arc2D.Double(s*.32,s*.18,s*.36,s*.4,0,180,Arc2D.OPEN));
                        break;
                    case "check":
                        g2.drawLine((int)(s*.2),(int)(s*.52),(int)(s*.42),(int)(s*.74));
                        g2.drawLine((int)(s*.42),(int)(s*.74),(int)(s*.8),(int)(s*.28));
                        break;
                    case "x":
                        g2.drawLine((int)(s*.25),(int)(s*.25),(int)(s*.75),(int)(s*.75));
                        g2.drawLine((int)(s*.75),(int)(s*.25),(int)(s*.25),(int)(s*.75));
                        break;
                    case "warn":
                        g2.drawLine((int)(s*.5),(int)(s*.16),(int)(s*.86),(int)(s*.8));
                        g2.drawLine((int)(s*.86),(int)(s*.8),(int)(s*.14),(int)(s*.8));
                        g2.drawLine((int)(s*.14),(int)(s*.8),(int)(s*.5),(int)(s*.16));
                        g2.drawLine((int)(s*.5),(int)(s*.42),(int)(s*.5),(int)(s*.6));
                        g2.fill(new Ellipse2D.Double(s*.46,s*.66,s*.08,s*.08));
                        break;
                    case "eye":
                        g2.draw(new Arc2D.Double(s*.12,s*.26,s*.76,s*.5,0,180,Arc2D.OPEN));
                        g2.draw(new Arc2D.Double(s*.12,s*.26,s*.76,s*.5,180,180,Arc2D.OPEN));
                        g2.draw(new Ellipse2D.Double(s*.38,s*.38,s*.24,s*.24));
                        break;
                    case "dot":
                        g2.fill(new Ellipse2D.Double(s*.15,s*.15,s*.7,s*.7));
                        break;
                    default:
                        g2.draw(new Ellipse2D.Double(s*.2,s*.2,s*.6,s*.6));
                }
                g2.dispose();
            }
        };
    }
}