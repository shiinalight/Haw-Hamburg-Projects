package simulateSteps;

import java.awt.Point;

/*
 * This code demonstrates the use of object-oriented design patterns,
 * especially the Strategy Pattern (and also shows polymorphism).
 *
 * The idea is: both Dog and Pedestrian are movable entities.
 * Each may have a different way to move to a destination.
 * By defining a common moveTo(Point destination) method, we can let
 * each class implement its own strategy for movement (e.g., walking, running).
 *
 * This is a classic example of the Strategy Pattern:
 * - Define a family of algorithms (move strategies)
 * - Encapsulate each one (e.g., as a MoveStrategy)
 * - Make them interchangeable for different entities
 *
 * Even if we do not use a separate strategy object here,
 * this code is a starting point for such patterns and 
 * demonstrates polymorphism—calling the same method on different objects.
 */


public class Test {
    public static void main(String[] args) {
        Point destination = new Point(100, 10);
        Point start = new Point(30, 10);
        Dog leika = new Dog(start);
        Pedestrian john = new Pedestrian(start);

        /*
         * Each object may move differently to the destination:
         * If you apply the Strategy Pattern, you can plug in different
         * MoveStrategy implementations for Dog and Pedestrian.
         *
         * For example, Dog could use a "RunStrategy", Pedestrian a "WalkStrategy".
         * Calling moveTo() uses the algorithm appropriate for the object.
         */
        
        john.moveTo(destination);
        leika.moveTo(destination);
    }
}
