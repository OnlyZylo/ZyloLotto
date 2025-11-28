package net.onlyzylo.zylolotto.utils;

import java.util.Random;

public class LottoUtils {
    public static String generateRandomNumbers() {
        Random random = new Random();
        StringBuilder numbers = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            numbers.append(random.nextInt(10));
        }
        return numbers.toString();
    }
}
