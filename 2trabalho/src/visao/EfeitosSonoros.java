package visao;

import java.awt.Toolkit;

public class EfeitosSonoros {
    public static void tocarAcerto() {
        Toolkit.getDefaultToolkit().beep();
    }

    public static void tocarErro() {
        Toolkit.getDefaultToolkit().beep();
        try { Thread.sleep(100); } catch (InterruptedException e) {}
        Toolkit.getDefaultToolkit().beep();
    }

    public static void tocarAfundou() {
        for(int i = 0; i < 3; i++) {
            Toolkit.getDefaultToolkit().beep();
            try { Thread.sleep(150); } catch (InterruptedException e) {}
        }
    }
}