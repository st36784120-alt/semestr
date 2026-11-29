import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class Task1UniquePointsAndSets {
    private static class Point2D {
        private final int x;
        private final int y;

        Point2D(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public double distanceFromOrigin() {
            return Math.hypot((double) x, y);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Point2D other)) return false;
            return x == other.x && y == other.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }

        @Override
        public String toString() {
            return "(" + x + "; " + y + ")";
        }
    }

    private static class PointSetUtils {
        static HashSet<Point2D> union(HashSet<Point2D> a, HashSet<Point2D> b) {
            HashSet<Point2D> result = new HashSet<>(a);
            result.addAll(b);
            return result;
        }

        static HashSet<Point2D> intersection(HashSet<Point2D> a, HashSet<Point2D> b) {
            HashSet<Point2D> result = new HashSet<>(a);
            result.retainAll(b);
            return result;
        }

        static HashSet<Point2D> difference(HashSet<Point2D> a, HashSet<Point2D> b) {
            HashSet<Point2D> result = new HashSet<>(a);
            result.removeAll(b);
            return result;
        }

        static int removeFarPoints(HashSet<Point2D> points, double maxRadius) {
            int removedCount = 0;
            Iterator<Point2D> it = points.iterator();
            while (it.hasNext()) {
                if (it.next().distanceFromOrigin() > maxRadius) {
                    it.remove();
                    removedCount++;
                }
            }
            return removedCount;
        }
    }

    public static void main(String[] args) {
        ArrayList<Point2D> sensorAList = new ArrayList<>(List.of(
                new Point2D(0, 0),
                new Point2D(3, 4),
                new Point2D(1, 2),
                new Point2D(3, 4),
                new Point2D(6, 8),
                new Point2D(5, 0),
                new Point2D(1, 2)
        ));

        ArrayList<Point2D> sensorBList = new ArrayList<>(List.of(
                new Point2D(3, 4),
                new Point2D(5, 0),
                new Point2D(2, 2),
                new Point2D(8, 6),
                new Point2D(2, 2),
                new Point2D(0, 10)
        ));

        HashSet<Point2D> setA = new HashSet<>(sensorAList);
        HashSet<Point2D> setB = new HashSet<>(sensorBList);

        HashSet<Point2D> unionSet = PointSetUtils.union(setA, setB);
        HashSet<Point2D> intersectionSet = PointSetUtils.intersection(setA, setB);
        HashSet<Point2D> differenceSet = PointSetUtils.difference(setA, setB);

        System.out.println("================ 📡 ГЕОДЕЗИЧНИЙ РАДАР: HASHSET ТА ITERATOR 📡 ================");
        System.out.println("Сенсор A: отримано " + sensorAList.size() + " точок -> унікальних (HashSet): " + setA.size() + " " + setA);
        System.out.println("Сенсор B: отримано " + sensorBList.size() + " точок -> унікальних (HashSet): " + setB.size() + " " + setB);
        System.out.println();
        System.out.println("--- Операції над множинами (HashSet) ---");
        System.out.println("Об'єднання (A U B) [" + unionSet.size() + "]:  " + unionSet);
        System.out.println("Перетин (A ∩ B) [" + intersectionSet.size() + "]:     " + intersectionSet);
        System.out.println("Різниця (A \\ B) [" + differenceSet.size() + "]:     " + differenceSet);
        System.out.println();

        double maxRadius = 7.0;
        int removed = PointSetUtils.removeFarPoints(unionSet, maxRadius);

        System.out.printf(Locale.US, "--- Фільтрація через Iterator (R_max = %.1f) ---%n", maxRadius);
        System.out.println("Видалено точок поза радіусом: " + removed);
        System.out.println("Залишилось у зоні [" + unionSet.size() + "]:   " + unionSet);
        System.out.println("==============================================================================");
    }
}
