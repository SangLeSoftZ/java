package com.example.demo.exercises.bai3;

import java.util.List;

public class TinhTuoiTrungBinh {

    public static void main(String[] args) {
        List<Integer> tuoi = List.of(15, 22, 17, 30, 16, 45);

        double tuoiTrungBinh = tuoi.stream()
                .filter(t -> t >= 18)
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);

        System.out.println("Danh sách tuổi: " + tuoi);
        System.out.printf("Tuổi trung bình (>= 18): %.1f%n", tuoiTrungBinh);
    }
}
