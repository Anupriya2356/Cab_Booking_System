import java.util.*;
import java.sql.*;

public class RideBookingSystem {

    public List<Ride> listRide=new ArrayList<>();
    public List<User> userList=new ArrayList<>();
    public List<Booking> bookList=new ArrayList<>();

    public List<User> showAllUser(){
        try(Connection con = DBConnection.getConnection()){
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM users");
            while(rs.next()){
                User u = new User(
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getLong("mobile"),
                        rs.getString("password")
                );
                userList.add(u);
            }
        } catch(Exception e){
            e.printStackTrace();
        }
        return userList;
    }
    public void register(String name,String email, long mobile,String password){
        try (Connection con = DBConnection.getConnection()) {

            String sql = "INSERT INTO users(name,email,mobile,password) VALUES(?,?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setLong(3, mobile);
            ps.setString(4, password);

            ps.executeUpdate();
            System.out.println("User registered in DB successfully");

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Email or Mobile already exists");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public User login(String email,String password) {
        try (Connection con = DBConnection.getConnection()) {

            String sql = "SELECT * FROM users WHERE email=? AND password=?";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                User user = new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getLong("mobile"),
                        rs.getString("password")
                );
                System.out.println("Login successful from DB");
                return user;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("Invalid credentials");
        return null;
    }

    public void updateUser(String email,String newName){
        for (User user : userList) {
            if (user.email.equals(email)) {
                user.name = newName;
                System.out.println("User updated");
                return;
            }
        }
    }
    public void deleteUser(String email){
        userList.removeIf(user -> user.email.equals(email));
        System.out.println("User deleted");
    }

    // Basically creating the ride for reuse we create the separate function ased on the requirement it can be reuse
    public void createRide(String source, String destination, int totalSeat, int availableSeat,Double fare,User user){
        try (Connection con = DBConnection.getConnection()) {

            String sql = """
            INSERT INTO rides(source,destination,total_seat,available_seat,fare,created_by)
            VALUES(?,?,?,?,?,?)
        """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, source);
            ps.setString(2, destination);
            ps.setInt(3, totalSeat);
            ps.setInt(4, totalSeat);
            ps.setDouble(5, fare);
            ps.setInt(6, 1); // user id (for now hardcoded, later fetch properly)

            ps.executeUpdate();
            System.out.println("Ride created in DB");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Ride> showAllRide(){
        try(Connection con = DBConnection.getConnection()){
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM rides");
            while(rs.next()){
                Ride r = new Ride(
                        rs.getInt("id"), // ID column in rides table
                        rs.getString("source"),
                        rs.getString("Destination"),
                        rs.getInt("total_seat"),
                        rs.getInt("available_seat"),
                        rs.getDouble("fare"),
                        new User(rs.getString("created_by"), "", 0, "") // only name for reference
                );
                listRide.add(r);
            }
        } catch(Exception e){
            e.printStackTrace();
        }
        return listRide;
    }

    public Ride searchRide(String source,String destination){
        try(Connection con = DBConnection.getConnection()){
            PreparedStatement ps = con.prepareStatement("SELECT * FROM rides WHERE source=? AND destination=?");
            ps.setString(1, source);
            ps.setString(2, destination);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                return new Ride(
                        rs.getInt("id"),
                        rs.getString("source"),
                        rs.getString("Destination"),
                        rs.getInt("total_seat"),
                        rs.getInt("available_seat"),
                        rs.getDouble("fare"),
                        new User(rs.getString("created_by"), "", 0, "")
                );
            }
        } catch(Exception e){
            e.printStackTrace();
        }
        return null;
    }

    public void updateRide(Ride ride, int seats) {
        ride.available_seat = seats;
    }

    public void deleteRide(Ride ride) {
        listRide.remove(ride);
    }


    public void BookRide(Ride ride, User user, int seats){
        try(Connection con = DBConnection.getConnection()){

            // 1️⃣ Check available seats
            PreparedStatement psCheck = con.prepareStatement(
                    "SELECT available_seat FROM rides WHERE id=?"
            );
            psCheck.setInt(1, ride.id);
            ResultSet rs = psCheck.executeQuery();

            if(rs.next()){
                int available = rs.getInt("available_seat");
                if(available < seats){
                    System.out.println("Not enough seats!");
                    return;
                }
            }

            // 2️⃣ Insert booking (MATCHING columns)
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO bookings(ride_id, user_id, total_seat, total_fare) VALUES(?,?,?,?)"
            );
            ps.setInt(1, ride.id);
            ps.setInt(2, user.id);   // 👈 VERY IMPORTANT (user_id)
            ps.setInt(3, seats);
            ps.setDouble(4, seats * ride.fare);
            ps.executeUpdate();

            // 3️⃣ Update available seats
            PreparedStatement psUpdate = con.prepareStatement(
                    "UPDATE rides SET available_seat = available_seat - ? WHERE id=?"
            );
            psUpdate.setInt(1, seats);
            psUpdate.setInt(2, ride.id);
            psUpdate.executeUpdate();

            System.out.println("Ride booked successfully!");

        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    public List<Booking> showAllBooking(){

        return bookList;
    }

    public List<Booking> getUserBookRide(User user){
        // list of all booked by user
        List<Booking> result = new ArrayList<>();
        for (Booking booking : bookList) {
            if (booking.user.equals(user)) {
                result.add(booking);
            }
        }
        return result;
    }

    public void updateBooking(int bookingId,int newSeats){
        // total seats booked
        for (Booking booking : bookList) {
            if (booking.booking_id == bookingId) {
                int diff = newSeats - booking.total_seat;
                if (booking.ride.available_seat >= diff) {
                    booking.ride.available_seat -= diff;
                    booking.total_seat = newSeats;
                    booking.total_fare = newSeats * booking.ride.fare;
                    System.out.println("Booking updated");
                }
                return;
            }
        }
    }

    public void deleteBooking(int bookingId){
        // delete kar doo agr book nhi karna
        Iterator<Booking> it = bookList.iterator();
        while (it.hasNext()) {
            Booking booking = it.next();
            if (booking.booking_id == bookingId) {
                booking.ride.available_seat += booking.total_seat;
                it.remove();
                System.out.println("Booking cancelled");
                return;
            }
        }
    }

    // Future Scope
    // Authentication && Authorization
    // maps
    // ai chatbot
    // ai fair recommendation
    // fair bargning

}
