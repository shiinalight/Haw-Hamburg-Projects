package carsequipment;


public class Test {
    public static void main(String[] args) {
        ModelA myCar = new ModelA();
        AirCon withAirCon = new AirCon(myCar);
        Navi withNaviAndAirCon = new Navi(withAirCon);
        Leather withAll = new Leather(withNaviAndAirCon);

        System.out.println("My car is " + withAll.description());
        System.out.println("It costs " + withAll.getPrice() + " EUR");

        AirCon aCar = new AirCon(new Navi(new ModelB()));
        System.out.println("A car is " + aCar.description());
        System.out.println("It costs " + aCar.getPrice());
    }
}
