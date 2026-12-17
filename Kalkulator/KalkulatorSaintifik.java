package kalkulator;

public class KalkulatorSaintifik {

    private boolean modeDerajat = true;
    private double memori = 0;

    public boolean isModeDerajat() {
        return modeDerajat;
    }

    public void gantiMode() {
        modeDerajat = !modeDerajat;
    }

    public double getMemori() {
        return memori;
    }

    public void hapusMemori() {
        memori = 0;
    }

    public void tambahMemori(double nilai) {
        memori += nilai;
    }

    public double hitung(double a, double b, String operator) {
        switch (operator) {
            case "+":  return a + b;
            case "−":  return a - b;
            case "×":  return a * b;
            case "÷":
                if (b == 0) throw new ArithmeticException("Tidak bisa dibagi 0");
                return a / b;
            case "xʸ": return Math.pow(a, b);
            default:
                throw new ArithmeticException("Operator tidak dikenal");
        }
    }

    public double fungsi(String nama, double x) {
        switch (nama) {
            case "sin":  return Math.sin(keRadian(x));
            case "cos":  return Math.cos(keRadian(x));
            case "tan":  return Math.tan(keRadian(x));
            case "asin": return dariRadian(Math.asin(x));
            case "acos": return dariRadian(Math.acos(x));
            case "atan": return dariRadian(Math.atan(x));
            case "log":
                if (x <= 0) throw new ArithmeticException("log harus > 0");
                return Math.log10(x);
            case "ln":
                if (x <= 0) throw new ArithmeticException("ln harus > 0");
                return Math.log(x);
            case "√":
                if (x < 0) throw new ArithmeticException("Akar negatif");
                return Math.sqrt(x);
            case "x²":   return x * x;
            case "1/x":
                if (x == 0) throw new ArithmeticException("Tidak bisa dibagi 0");
                return 1.0 / x;
            case "n!":   return faktorial(x);
            case "%":    return x / 100.0;
            default:
                throw new ArithmeticException("Fungsi tidak dikenal");
        }
    }

    private double keRadian(double sudut) {
        return modeDerajat ? Math.toRadians(sudut) : sudut;
    }

    private double dariRadian(double radian) {
        return modeDerajat ? Math.toDegrees(radian) : radian;
    }

    private double faktorial(double x) {
        if (x < 0 || x != Math.floor(x)) {
            throw new ArithmeticException("Faktorial harus bulat >= 0");
        }
        if (x > 170) {
            throw new ArithmeticException("Angka terlalu besar");
        }
        double hasil = 1;
        for (int i = 2; i <= (int) x; i++) {
            hasil *= i;
        }
        return hasil;
    }
}
