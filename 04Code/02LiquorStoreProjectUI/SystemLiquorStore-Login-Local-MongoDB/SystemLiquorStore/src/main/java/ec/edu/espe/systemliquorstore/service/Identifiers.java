package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import java.util.stream.IntStream;

final class Identifiers {
    private Identifiers() {
    }

    static int nextAfter(IntStream usedIds) {
        int largestId = usedIds.max().orElse(0);
        if (largestId == Integer.MAX_VALUE) {
            throw new BusinessRuleException("No quedan identificadores disponibles.");
        }
        return largestId + 1;
    }
}
