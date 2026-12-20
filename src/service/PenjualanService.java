package service;

import dao.PenjualanDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import model.DetailPenjualan;
import model.KeranjangItem;
import model.Penjualan;
import model.TransaksiPenjualan;

public class PenjualanService {

    private final PenjualanDAO penjualanDAO;
    private final List<KeranjangItem> keranjang;

    public PenjualanService() {
        this.penjualanDAO = new PenjualanDAO();
        this.keranjang = new ArrayList<>();
    }

    public List<KeranjangItem> getProdukTersedia() throws SQLException {
        return penjualanDAO.getProdukTersedia();
    }

    public List<KeranjangItem> getKeranjang() {
        return keranjang;
    }

    public void tambahKeKeranjang(KeranjangItem produk, BigDecimal qty) {
        if (produk == null || qty == null || qty.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Produk tidak valid atau kuantitas harus lebih dari 0.");
        }

        for (KeranjangItem item : keranjang) {
            if (item.getIdProduk() == produk.getIdProduk()) {
                BigDecimal qtyBaru = item.getQty().add(qty);

                if (qtyBaru.compareTo(item.getStokTersedia()) > 0) {
                    throw new IllegalArgumentException(
                            "Stok tidak mencukupi. Tersedia: " + item.getStokTersedia()
                    );
                }

                item.setQty(qtyBaru);
                return;
            }
        }

        if (qty.compareTo(produk.getStokTersedia()) > 0) {
            throw new IllegalArgumentException(
                    "Stok tidak mencukupi. Tersedia: " + produk.getStokTersedia()
            );
        }

        keranjang.add(new KeranjangItem(
                produk.getIdProduk(),
                produk.getNamaProduk(),
                produk.getSatuan(),
                produk.getHargaJual(),
                produk.getStokTersedia(),
                qty
        ));
    }

    public void hapusDariKeranjang(int index) {
        if (index >= 0 && index < keranjang.size()) {
            keranjang.remove(index);
        }
    }

    public void kosongkanKeranjang() {
        keranjang.clear();
    }

    public BigDecimal hitungTotalKeranjang() {
        BigDecimal total = BigDecimal.ZERO;

        for (KeranjangItem item : keranjang) {
            total = total.add(item.getSubtotal());
        }

        return total;
    }

    public StrukPenjualan prosesCheckout(int idPengguna, String namaKasir,
                                         Integer idAnggota, String namaAnggota,
                                         BigDecimal uangBayar) throws SQLException {

        if (keranjang.isEmpty()) {
            throw new IllegalArgumentException("Keranjang belanja masih kosong.");
        }

        if (uangBayar == null || uangBayar.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Nominal pembayaran tidak valid.");
        }

        Penjualan penjualan = new Penjualan();
        penjualan.setNoTransaksi(generateNoTransaksi());
        penjualan.setTanggal(LocalDateTime.now());
        penjualan.setIdPengguna(idPengguna);
        penjualan.setNamaKasir(namaKasir);
        penjualan.setIdAnggota(idAnggota);
        penjualan.setNamaAnggota(namaAnggota);
        penjualan.setUangBayar(uangBayar);

        List<DetailPenjualan> details = new ArrayList<>();

        for (KeranjangItem item : keranjang) {
            details.add(new DetailPenjualan(
                    item.getIdProduk(),
                    item.getNamaProduk(),
                    item.getSatuan(),
                    item.getQty(),
                    item.getHargaJual()
            ));
        }

        TransaksiPenjualan transaksi = new TransaksiPenjualan(penjualan, details);
        transaksi.hitungTotal();

        if (!transaksi.validasi()) {
            throw new IllegalArgumentException(
                    "Pembayaran kurang dari total atau data transaksi tidak valid."
            );
        }

        boolean berhasil = penjualanDAO.simpanPenjualan(penjualan, details);

        if (!berhasil) {
            throw new SQLException("Transaksi gagal disimpan.");
        }

        keranjang.clear();

        return new StrukPenjualan(penjualan, details);
    }

    private String generateNoTransaksi() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
        return "TRX-" + LocalDateTime.now().format(formatter);
    }
}