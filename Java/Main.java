package Java;

import org.jpl7.Query;
import org.jpl7.Term;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args){
        Scanner input = new Scanner(System.in);
        int opt, optComponent;
        String s;
        boolean is_running = true;

        // Load Database
        new Query("consult('C:/Users/andir/Documents/MATERI/KULIAH/Semester 3/Pemrograman Lanjut/Pertemuan 14/Prolog/Database.pl')");
        System.out.println("=== Sistem Rekomendasi Komponen PC ===");
        
        while(is_running){
            System.out.println("1. Cari Rekomendasi");
            System.out.println("2. Keluar");

            s = input.nextLine().trim();
            
            try {
                opt = Integer.parseInt(s);
            }
            catch (NumberFormatException e){
                System.out.println("Masukan hanya bisa berupa angka.");
                continue;
            }

            switch(opt){
                case 1:
                    optComponent = -1;
                    // Ini nanti ada nampilin list komponen yang sudah dipilih
                    // Misal CPU : ..., GPU : ..., RAM : ..., Motherboard : ...
                    while(optComponent != 5){
                        System.out.println("1. Pilih CPU");
                        System.out.println("2. Pilih GPU");
                        System.out.println("3. Pilih RAM");
                        System.out.println("4. Pilih Motherboard");
                        System.out.println("5. Keluar");
                        optComponent = Integer.parseInt(input.nextLine().trim());
                        switch(optComponent){
                            case 1:
    
                                break;
                            case 2:
                                break;
                            case 3:
                                break;
                            case 4:
                                break;
                            default:
                                System.out.println("Opsi tidak valid, harap masukan opsi dalam rentang yang sediakan.");
                        }
                    }
                    break;
                case 2:
                    is_running = false;
                    break;
                default :
                    System.out.println("Harap masukkan angka sesuai dengan yang ada diopsi");
            }
        }

        System.out.println("Program berhenti.");


    }
}
