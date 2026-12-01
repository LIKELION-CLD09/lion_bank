package likelion.project.lionbank.common;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class AccountNumberGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int LENGTH = 13;

    public String generate() {

        StringBuilder sb = new StringBuilder(LENGTH);
        sb.append(RANDOM.nextInt(9) + 1);

        for (int i = 1; i < LENGTH; i++) sb.append(RANDOM.nextInt(10));

        return sb.toString();

    }

}
