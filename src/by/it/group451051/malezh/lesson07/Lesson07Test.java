package by.it.group451051.malezh.lesson07;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class Lesson07Test {

    @Test(timeout = 2000)
    public void A() throws Exception {
        A_EditDist instance = new A_EditDist();
        assertEquals("A1 failed", 0, instance.getDistanceEdinting("ab", "ab"));
        assertEquals("A2 failed", 3, instance.getDistanceEdinting("short", "ports"));
        assertEquals("A3 failed", 5, instance.getDistanceEdinting("distance", "editing"));
        // проверка мемоизации на длинных строках (длина 100)
        String s1 = "a".repeat(100);
        String s2 = "b".repeat(100);
        assertEquals(100, instance.getDistanceEdinting(s1, s2));
    }

    @Test(timeout = 2000)
    public void B() throws Exception {
        B_EditDist instance = new B_EditDist();
        assertEquals("B1 failed", 0, instance.getDistanceEdinting("ab", "ab"));
        assertEquals("B2 failed", 3, instance.getDistanceEdinting("short", "ports"));
        assertEquals("B3 failed", 5, instance.getDistanceEdinting("distance", "editing"));
        assertEquals(4, instance.getDistanceEdinting("abcd", ""));
        assertEquals(4, instance.getDistanceEdinting("", "abcd"));
    }

    @Test(timeout = 2000)
    public void C() throws Exception {
        C_EditDist instance = new C_EditDist();
        assertEquals("C1 failed", "#,#,", instance.getDistanceEdinting("ab", "ab"));
        String shortPorts = instance.getDistanceEdinting("short", "ports");
        assertEquals("C2 failed", 4, shortPorts.split("#").length);
        assertEquals("ports", applyPrescription("short", shortPorts));

        String distEdit = instance.getDistanceEdinting("distance", "editing");
        assertEquals("C3 failed", 5, distEdit.split("#").length);
        assertEquals("editing", applyPrescription("distance", distEdit));

        assertEquals("+a,+b,+c,", instance.getDistanceEdinting("", "abc"));
        assertEquals("-a,-b,-c,", instance.getDistanceEdinting("abc", ""));
    }

    private String applyPrescription(String source, String prescription) {
        StringBuilder out = new StringBuilder();
        int idx = 0;
        for (String token : prescription.split(",")) {
            if (token.isEmpty()) {
                continue;
            }
            char op = token.charAt(0);
            if (op == '#') {
                out.append(source.charAt(idx++));
            } else if (op == '-') {
                idx++;
            } else if (op == '+') {
                out.append(token.charAt(1));
            } else if (op == '~') {
                out.append(token.charAt(1));
                idx++;
            }
        }
        return out.toString();
    }
}
