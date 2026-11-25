package Java;

import java.util.Scanner;

public class Main {
    public static void main(String[] args){
        Scanner input = new Scanner(System.in);
        int opt, optComponent;
        String s;
        boolean is_running = true;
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
                    // Ini nanti ada nampilin list komponen yang sudah dipilih
                    // Misal CPU : ..., GPU : ..., RAM : ..., Motherboard : ...
                    System.out.println("1. Pilih CPU");
                    System.out.println("2. Pilih GPU");
                    System.out.println("3. Pilih RAM");
                    System.out.println("4. Pilih Motherboard");
                    System.out.println("5. Keluar");
                    optComponent = Integer.parseInt(input.nextLine().trim());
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
