package model;

import java.math.BigDecimal;

public abstract class Transaksi {

    public abstract BigDecimal hitungTotal();

    public abstract boolean validasi();
}