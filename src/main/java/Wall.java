public class Wall {
    private Coordinate coordinate;

    public Wall(Coordinate coordinate) {
        this.coordinate = coordinate;
    }

    public Wall(Wall wall) {
        //this.coordinate = new Coordinate(wall.coordinate);
        this.coordinate = wall.coordinate;
    }


    public Coordinate getCoordinate() {
        return coordinate;
    }
}
