package g2fm.math;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** Karşılaştırma ölçütünün kendisi de yayımlanmış değerlerle sınanır. */
class IrreducibleSieveTest {

    /** GF(2) üzerinde derecesi 1, 2, 3, … olan indirgenemezlerin sayısı: OEIS A001037. */
    @Test
    void countsMatchPublishedSequence() {
        List<Integer> published = List.of(2, 1, 2, 3, 6, 9, 18, 30, 56, 99, 186, 335, 630);
        int[] irreducible = IrreducibleSieve.upToDegree(13).stream().toArray();

        List<Long> counts = IntStream.rangeClosed(1, 13)
                .mapToObj(degree -> IntStream.of(irreducible).filter(p -> IrreducibleSieve.degree(p) == degree).count())
                .toList();

        assertEquals(published.stream().map(Integer::longValue).toList(), counts);
    }
}
