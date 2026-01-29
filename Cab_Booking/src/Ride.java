public class Ride {
    int id;
    String source;
    String Destination;
    int total_seat;
    int available_seat;
    double fare;
    User createdBy;

    public Ride(int id, String source, String destination, int total_seat, int available_seat, double fare, User createdBy){
        this.id = id;
        this.source = source;
        this.Destination = destination;
        this.total_seat = total_seat;
        this.available_seat = available_seat;
        this.fare = fare;
        this.createdBy = createdBy;
    }

    public Ride(String source, String Destination, int total_seat, int available_seat, Double fare,User createdBy){
        this.source=source;
        this.Destination=Destination;
        this.total_seat=total_seat;
        this.available_seat=available_seat;
        this.fare=fare;
        this.createdBy=createdBy;
    }


    @Override
    public String toString() {
        return "Ride{" +
                "id=" +id +
                "source='" + source + '\'' +
                ", Destination='" + Destination + '\'' +
                ", total_seat=" + total_seat +
                ", available_seat=" + available_seat +
                ", fare=" + fare +
                ", createdBy=" + createdBy +
                '}';
    }
}
