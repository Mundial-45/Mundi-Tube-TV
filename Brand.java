import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

class Brand {
    public static void main(String[] args) throws Exception {
        for(String file : new String[]{"app_icon","app_banner","app_logo","app_logo_semi_red","app_logo_semi_grey"}) {
            boolean icon=file.equals("app_icon"), banner=file.equals("app_banner");
            int width=icon?384:640, height=icon?384:banner?360:156;
            BufferedImage img=new BufferedImage(width,height,BufferedImage.TYPE_INT_ARGB);
            Graphics2D g=img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if(icon||banner) {
                g.setPaint(new GradientPaint(0,0,new Color(0x102e4c),width,height,new Color(0x080e21)));
                g.fillRect(0,0,width,height);
            }
            if(!icon){
                if(banner){g.translate(30,110);g.scale(.91,.91);}
                g.setFont(new Font("SansSerif",Font.BOLD,56));
                g.setColor(Color.WHITE);
                g.drawString("Mundi Tube",159,98);
                g.setColor(new Color(0x46f1cf));
                g.drawString("TV",543,98);
                g.scale(.40,.40);
            }
            g.setPaint(new GradientPaint(50,90,new Color(0x48f5ca),312,300,new Color(0x438cff)));
            g.setStroke(new BasicStroke(33,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            g.drawRoundRect(42,72,300,240,92,92);
            g.drawPolyline(new int[]{98,98,162,211},new int[]{248,133,197,148},4);
            g.setColor(Color.WHITE);
            g.fillPolygon(new int[]{213,213,298},new int[]{145,245,195},3);
            g.dispose();
            File dir=new File(args[0]+"/mipmap-nodpi");
            ImageIO.write(img,"png",new File(dir,file+".png"));
            if(icon) ImageIO.write(img,"png",new File(args[0]+"/mipmap-nodpi-v30/app_icon.png"));
        }
    }
}
