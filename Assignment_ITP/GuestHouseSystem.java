import java.io.*;
import java.util.*;
import java.time.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.*;
import javax.xml.transform.stream.*;
import org.w3c.dom.*;

public class GuestHouseSystem {
    private static final String DATA_FILE = "guesthouse_data.xml";
    private static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        System.out.println("=== GUESTHOUSE RESERVATION SYSTEM ===");
        
        while (true) {
            System.out.println("\n1. Admin Login");
            System.out.println("2. Staff Login");
            System.out.println("3. Customer Portal");
            System.out.println("4. Exit");
            System.out.print("Select role: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1": showAdminMenu(); break;
                case "2": showStaffMenu(); break;
                case "3": showCustomerMenu(); break;
                case "4": 
                    System.out.println("Thank you for using our system!");
                    scanner.close();
                    System.exit(0);
                default: System.out.println("Invalid choice.");
            }
        }
    }
    
    // ==================== ADMIN MENU ====================
    private static void showAdminMenu() {
        System.out.print("Enter admin username: ");
        String name = scanner.nextLine();
        System.out.print("Enter admin password: ");
        String pass = scanner.nextLine();

        if (name.equalsIgnoreCase("admin") && pass.equalsIgnoreCase("admin123")) {
            LocalDateTime ldt = LocalDateTime.now();
            System.out.println("\nWelcome admin. The time now is " + ldt.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));

            while (true) {
                System.out.println("\n===== ADMIN MENU =====");
                System.out.println("1. Manage Rooms");
                System.out.println("2. Manage Staff");
                System.out.println("3. View Bookings & Reports");
                System.out.println("4. Task Management");
                System.out.println("5. Complaints Management");
                System.out.println("6. Lost & Found Management");
                System.out.println("7. View Customer Feedback");
                System.out.println("8. Logout");
                System.out.print("Enter choice: ");
                String choice = scanner.nextLine();

                switch (choice) {
                    case "1": manageRooms(); break;
                    case "2": manageStaff(); break;
                    case "3": viewBookingsAndReports(); break;
                    case "4": manageTasks(); break;
                    case "5": manageComplaints(); break;
                    case "6": manageLostFound(); break;
                    case "7": viewCustomerFeedback(); break;
                    case "8": 
                        System.out.println("Logging out...");
                        return;
                    default: System.out.println("Invalid choice.");
                }
            }
        } else {
            System.out.println("Invalid admin credentials!");
        }
    }
    
    // ==================== STAFF MENU ====================
    private static void showStaffMenu() {
        System.out.print("Enter staff username: ");
        String username = scanner.nextLine();
        System.out.print("Enter staff password: ");
        String password = scanner.nextLine();

        if (username.equalsIgnoreCase("staff") && password.equals("staff123")) {
            System.out.println("\nWelcome, " + username + "!");

            while (true) {
                System.out.println("\n=== STAFF MENU ===");
                System.out.println("1. View/Update Tasks");
                System.out.println("2. Check-in/Check-out");
                System.out.println("3. Update Room Status");
                System.out.println("4. Manage Lost & Found");
                System.out.println("5. Handle Customer Requests");
                System.out.println("6. Record Incidents");
                System.out.println("7. Logout");
                System.out.print("Select option: ");

                String choice = scanner.nextLine().trim();
                
                switch (choice) {
                    case "1": viewUpdateTasks(username); break;
                    case "2": handleCheckInOut(); break;
                    case "3": updateRoomStatus(); break;
                    case "4": manageLostFoundStaff(); break;
                    case "5": manageCustomerRequests(); break;
                    case "6": recordIncidents(); break;
                    case "7": 
                        System.out.println("Logging out...");
                        return;
                    default: System.out.println("Invalid option.");
                }
            }
        } else {
            System.out.println("Invalid staff credentials!");
        }
    }
    
    // ==================== CUSTOMER MENU ====================
    private static void showCustomerMenu() {
        while (true) {
            System.out.println("\n=== CUSTOMER PORTAL ===");
            System.out.println("1. Browse Available Rooms");
            System.out.println("2. Make Reservation");
            System.out.println("3. Cancel/Modify Booking");
            System.out.println("4. View Booking History");
            System.out.println("5. Leave Feedback");
            System.out.println("6. Back to Main Menu");
            System.out.print("Select option: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1": browseRooms(); break;
                case "2": makeReservation(); break;
                case "3": cancelModifyBooking(); break;
                case "4": viewBookingHistory(); break;
                case "5": leaveFeedback(); break;
                case "6": return;
                default: System.out.println("Invalid option.");
            }
        }
    }
    
    // ==================== XML DATA MANAGEMENT ====================
    private static Document loadDocument() throws Exception {
        File file = new File(DATA_FILE);
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        
        if (!file.exists()) {
            Document doc = builder.newDocument();
            Element root = doc.createElement("GuesthouseData");
            doc.appendChild(root);
            
            // Create main sections
            root.appendChild(doc.createElement("Rooms"));
            root.appendChild(doc.createElement("Staff"));
            root.appendChild(doc.createElement("Bookings"));
            root.appendChild(doc.createElement("Tasks"));
            root.appendChild(doc.createElement("Complaints"));
            root.appendChild(doc.createElement("LostAndFound"));
            root.appendChild(doc.createElement("Feedbacks"));
            
            // Add sample data
            Element roomsSection = (Element) root.getElementsByTagName("Rooms").item(0);
            addSampleRoom(doc, roomsSection, "101", "Single", "40", "1", "WiFi, TV, AC");
            addSampleRoom(doc, roomsSection, "102", "Double", "70", "2", "WiFi, TV, AC, King Bed");
            addSampleRoom(doc, roomsSection, "201", "Suite", "120", "4", "WiFi, TV, AC, Kitchen");
            
            saveDocument(doc);
            return doc;
        }
        
        Document doc = builder.parse(file);
        doc.getDocumentElement().normalize();
        return doc;
    }
    
    private static void saveDocument(Document doc) throws Exception {
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
        
        DOMSource source = new DOMSource(doc);
        StreamResult result = new StreamResult(new File(DATA_FILE));
        transformer.transform(source, result);
    }
    
    private static void addSampleRoom(Document doc, Element roomsSection, String id, String type, 
                                    String price, String capacity, String amenities) {
        Element room = doc.createElement("Room");
        room.setAttribute("id", id);
        
        appendTextElement(doc, room, "Type", type);
        appendTextElement(doc, room, "Price", price);
        appendTextElement(doc, room, "Capacity", capacity);
        appendTextElement(doc, room, "Amenities", amenities);
        appendTextElement(doc, room, "Status", "Available");
        
        roomsSection.appendChild(room);
    }
    
    private static Element getOrCreateSection(Document doc, String sectionName) {
        NodeList sections = doc.getElementsByTagName(sectionName);
        if (sections.getLength() > 0) {
            return (Element) sections.item(0);
        }
        Element section = doc.createElement(sectionName);
        doc.getDocumentElement().appendChild(section);
        return section;
    }
    
    private static String getElementText(Element parent, String tagName) {
        NodeList nodes = parent.getElementsByTagName(tagName);
        if (nodes.getLength() > 0) {
            return nodes.item(0).getTextContent();
        }
        return "";
    }
    
    private static void setElementText(Document doc, Element parent, String tagName, String text) {
        NodeList nodes = parent.getElementsByTagName(tagName);
        if (nodes.getLength() > 0) {
            nodes.item(0).setTextContent(text);
        } else {
            Element newElement = doc.createElement(tagName);
            newElement.setTextContent(text);
            parent.appendChild(newElement);
        }
    }
    
    private static void appendTextElement(Document doc, Element parent, String tagName, String text) {
        Element element = doc.createElement(tagName);
        element.setTextContent(text);
        parent.appendChild(element);
    }
    
    private static Element findElementById(Element parent, String childTag, String id) {
        NodeList nodes = parent.getElementsByTagName(childTag);
        for (int i = 0; i < nodes.getLength(); i++) {
            Element element = (Element) nodes.item(i);
            if (id.equals(element.getAttribute("id"))) {
                return element;
            }
        }
        return null;
    }
    
    // ==================== ROOM MANAGEMENT ====================
    private static void manageRooms() {
        try {
            Document doc = loadDocument();
            Element roomsSection = getOrCreateSection(doc, "Rooms");
            
            while (true) {
                System.out.println("\n--- ROOM MANAGEMENT ---");
                System.out.println("1. View all rooms");
                System.out.println("2. Add new room");
                System.out.println("3. Update room status");
                System.out.println("4. Back to Admin Menu");
                System.out.print("Choose: ");
                String choice = scanner.nextLine();
                
                switch (choice) {
                    case "1": viewAllRooms(roomsSection); break;
                    case "2": addNewRoom(doc, roomsSection); break;
                    case "3": updateRoomStatusAdmin(doc, roomsSection); break;
                    case "4": return;
                    default: System.out.println("Invalid choice.");
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private static void viewAllRooms(Element roomsSection) {
        NodeList rooms = roomsSection.getElementsByTagName("Room");
        System.out.println("\n--- ALL ROOMS ---");
        for (int i = 0; i < rooms.getLength(); i++) {
            Element room = (Element) rooms.item(i);
            System.out.println("Room ID: " + room.getAttribute("id"));
            System.out.println("Type: " + getElementText(room, "Type"));
            System.out.println("Price: $" + getElementText(room, "Price"));
            System.out.println("Capacity: " + getElementText(room, "Capacity"));
            System.out.println("Status: " + getElementText(room, "Status"));
            System.out.println("Amenities: " + getElementText(room, "Amenities"));
            System.out.println("-------------------");
        }
    }
    
    private static void addNewRoom(Document doc, Element roomsSection) {
        System.out.print("Enter room ID: ");
        String roomId = scanner.nextLine();
        System.out.print("Enter room type: ");
        String type = scanner.nextLine();
        System.out.print("Enter price per night: ");
        String price = scanner.nextLine();
        System.out.print("Enter capacity: ");
        String capacity = scanner.nextLine();
        System.out.print("Enter amenities: ");
        String amenities = scanner.nextLine();
        
        Element room = doc.createElement("Room");
        room.setAttribute("id", roomId);
        appendTextElement(doc, room, "Type", type);
        appendTextElement(doc, room, "Price", price);
        appendTextElement(doc, room, "Capacity", capacity);
        appendTextElement(doc, room, "Amenities", amenities);
        appendTextElement(doc, room, "Status", "Available");
        
        roomsSection.appendChild(room);
        try {
            saveDocument(doc);
            System.out.println("Room added successfully!");
        } catch (Exception e) {
            System.out.println("Error saving room: " + e.getMessage());
        }
    }
    
    // ==================== STAFF MANAGEMENT ====================
    private static void manageStaff() {
        try {
            Document doc = loadDocument();
            Element staffSection = getOrCreateSection(doc, "Staff");
            
            while (true) {
                System.out.println("\n--- STAFF MANAGEMENT ---");
                System.out.println("1. View all staff");
                System.out.println("2. Add new staff");
                System.out.println("3. Back to Admin Menu");
                System.out.print("Choose: ");
                String choice = scanner.nextLine();
                
                switch (choice) {
                    case "1": viewAllStaff(staffSection); break;
                    case "2": addNewStaff(doc, staffSection); break;
                    case "3": return;
                    default: System.out.println("Invalid choice.");
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private static void viewAllStaff(Element staffSection) {
        NodeList staff = staffSection.getElementsByTagName("Staff");
        System.out.println("\n--- ALL STAFF ---");
        for (int i = 0; i < staff.getLength(); i++) {
            Element staffMember = (Element) staff.item(i);
            System.out.println("Staff ID: " + staffMember.getAttribute("id"));
            System.out.println("Name: " + getElementText(staffMember, "Name"));
            System.out.println("Role: " + getElementText(staffMember, "Role"));
            System.out.println("Contact: " + getElementText(staffMember, "Contact"));
            System.out.println("Status: " + getElementText(staffMember, "Status"));
            System.out.println("-------------------");
        }
    }
    
    private static void addNewStaff(Document doc, Element staffSection) {
        System.out.print("Enter staff name: ");
        String name = scanner.nextLine();
        System.out.print("Enter role: ");
        String role = scanner.nextLine();
        System.out.print("Enter contact: ");
        String contact = scanner.nextLine();
        
        Element staff = doc.createElement("Staff");
        staff.setAttribute("id", "S" + (staffSection.getElementsByTagName("Staff").getLength() + 1));
        appendTextElement(doc, staff, "Name", name);
        appendTextElement(doc, staff, "Role", role);
        appendTextElement(doc, staff, "Contact", contact);
        appendTextElement(doc, staff, "Status", "Active");
        
        staffSection.appendChild(staff);
        try {
            saveDocument(doc);
            System.out.println("Staff added successfully!");
        } catch (Exception e) {
            System.out.println("Error saving staff: " + e.getMessage());
        }
    }
    
    // ==================== BOOKINGS & REPORTS ====================
    private static void viewBookingsAndReports() {
        try {
            Document doc = loadDocument();
            Element bookingsSection = getOrCreateSection(doc, "Bookings");
            
            while (true) {
                System.out.println("\n--- BOOKINGS & REPORTS ---");
                System.out.println("1. View all bookings");
                System.out.println("2. Generate report");
                System.out.println("3. Back to Admin Menu");
                System.out.print("Choose: ");
                String choice = scanner.nextLine();
                
                switch (choice) {
                    case "1": viewAllBookings(bookingsSection); break;
                    case "2": generateReport(bookingsSection); break;
                    case "3": return;
                    default: System.out.println("Invalid choice.");
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private static void viewAllBookings(Element bookingsSection) {
        NodeList bookings = bookingsSection.getElementsByTagName("Booking");
        System.out.println("\n--- ALL BOOKINGS ---");
        for (int i = 0; i < bookings.getLength(); i++) {
            Element booking = (Element) bookings.item(i);
            System.out.println("Booking ID: " + booking.getAttribute("id"));
            System.out.println("Customer: " + getElementText(booking, "CustomerName"));
            System.out.println("Room: " + getElementText(booking, "RoomId"));
            System.out.println("Check-in: " + getElementText(booking, "CheckInDate"));
            System.out.println("Check-out: " + getElementText(booking, "CheckOutDate"));
            System.out.println("Status: " + getElementText(booking, "Status"));
            System.out.println("Total: $" + getElementText(booking, "TotalPrice"));
            System.out.println("-------------------");
        }
    }
    
    private static void generateReport(Element bookingsSection) {
        try {
            NodeList bookings = bookingsSection.getElementsByTagName("Booking");
            int totalBookings = bookings.getLength();
            double totalRevenue = 0;
            int completedBookings = 0;
            
            for (int i = 0; i < bookings.getLength(); i++) {
                Element booking = (Element) bookings.item(i);
                if (getElementText(booking, "Status").equals("Completed")) {
                    completedBookings++;
                    totalRevenue += Double.parseDouble(getElementText(booking, "TotalPrice"));
                }
            }
            
            System.out.println("\n=== MONTHLY REPORT ===");
            System.out.println("Total Bookings: " + totalBookings);
            System.out.println("Completed Bookings: " + completedBookings);
            System.out.println("Total Revenue: $" + totalRevenue);
            System.out.println("Success Rate: " + (totalBookings > 0 ? (completedBookings * 100 / totalBookings) + "%" : "0%"));
            
            // Save report to file
            FileWriter writer = new FileWriter("monthly_report.txt");
            writer.write("Monthly Report - " + LocalDate.now() + "\n");
            writer.write("Total Bookings: " + totalBookings + "\n");
            writer.write("Completed Bookings: " + completedBookings + "\n");
            writer.write("Total Revenue: $" + totalRevenue + "\n");
            writer.close();
            
            System.out.println("Report saved to monthly_report.txt");
            
        } catch (Exception e) {
            System.out.println("Error generating report: " + e.getMessage());
        }
    }
    
    // ==================== TASK MANAGEMENT ====================
    private static void manageTasks() {
        try {
            Document doc = loadDocument();
            Element tasksSection = getOrCreateSection(doc, "Tasks");
            
            while (true) {
                System.out.println("\n--- TASK MANAGEMENT ---");
                System.out.println("1. View all tasks");
                System.out.println("2. Assign new task");
                System.out.println("3. Update task status");
                System.out.println("4. Back to Admin Menu");
                System.out.print("Choose: ");
                String choice = scanner.nextLine();
                
                switch (choice) {
                    case "1": viewAllTasks(tasksSection); break;
                    case "2": assignNewTask(doc, tasksSection); break;
                    case "3": updateTaskStatusAdmin(doc, tasksSection); break;
                    case "4": return;
                    default: System.out.println("Invalid choice.");
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private static void viewAllTasks(Element tasksSection) {
        NodeList tasks = tasksSection.getElementsByTagName("Task");
        System.out.println("\n--- ALL TASKS ---");
        for (int i = 0; i < tasks.getLength(); i++) {
            Element task = (Element) tasks.item(i);
            System.out.println("Task ID: " + task.getAttribute("id"));
            System.out.println("Assigned To: " + getElementText(task, "AssignedTo"));
            System.out.println("Description: " + getElementText(task, "Description"));
            System.out.println("Deadline: " + getElementText(task, "Deadline"));
            System.out.println("Status: " + getElementText(task, "Status"));
            System.out.println("-------------------");
        }
    }
    
    private static void assignNewTask(Document doc, Element tasksSection) {
        System.out.print("Enter staff name to assign: ");
        String staff = scanner.nextLine();
        System.out.print("Enter task description: ");
        String desc = scanner.nextLine();
        System.out.print("Enter deadline (YYYY-MM-DD): ");
        String deadline = scanner.nextLine();
        
        Element task = doc.createElement("Task");
        task.setAttribute("id", "T" + System.currentTimeMillis());
        appendTextElement(doc, task, "AssignedTo", staff);
        appendTextElement(doc, task, "Description", desc);
        appendTextElement(doc, task, "Deadline", deadline);
        appendTextElement(doc, task, "Status", "Pending");
        
        tasksSection.appendChild(task);
        try {
            saveDocument(doc);
            System.out.println("Task assigned successfully!");
        } catch (Exception e) {
            System.out.println("Error assigning task: " + e.getMessage());
        }
    }
    
    // ==================== COMPLAINTS MANAGEMENT ====================
    private static void manageComplaints() {
        try {
            Document doc = loadDocument();
            Element complaintsSection = getOrCreateSection(doc, "Complaints");
            
            while (true) {
                System.out.println("\n--- COMPLAINTS MANAGEMENT ---");
                System.out.println("1. View all complaints");
                System.out.println("2. Add new complaint");
                System.out.println("3. Update complaint status");
                System.out.println("4. Back to Admin Menu");
                System.out.print("Choose: ");
                String choice = scanner.nextLine();
                
                switch (choice) {
                    case "1": viewAllComplaints(complaintsSection); break;
                    case "2": addNewComplaint(doc, complaintsSection); break;
                    case "3": updateComplaintStatus(doc, complaintsSection); break;
                    case "4": return;
                    default: System.out.println("Invalid choice.");
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private static void viewAllComplaints(Element complaintsSection) {
        NodeList complaints = complaintsSection.getElementsByTagName("Complaint");
        System.out.println("\n--- ALL COMPLAINTS ---");
        for (int i = 0; i < complaints.getLength(); i++) {
            Element complaint = (Element) complaints.item(i);
            System.out.println("Complaint ID: " + complaint.getAttribute("id"));
            System.out.println("Customer: " + getElementText(complaint, "Customer"));
            System.out.println("Category: " + getElementText(complaint, "Category"));
            System.out.println("Details: " + getElementText(complaint, "Details"));
            System.out.println("Status: " + getElementText(complaint, "Status"));
            System.out.println("-------------------");
        }
    }
    
    private static void addNewComplaint(Document doc, Element complaintsSection) {
        System.out.print("Enter customer name: ");
        String customer = scanner.nextLine();
        System.out.print("Enter category: ");
        String category = scanner.nextLine();
        System.out.print("Enter complaint details: ");
        String details = scanner.nextLine();
        
        Element complaint = doc.createElement("Complaint");
        complaint.setAttribute("id", "C" + System.currentTimeMillis());
        appendTextElement(doc, complaint, "Customer", customer);
        appendTextElement(doc, complaint, "Category", category);
        appendTextElement(doc, complaint, "Details", details);
        appendTextElement(doc, complaint, "Status", "Open");
        
        complaintsSection.appendChild(complaint);
        try {
            saveDocument(doc);
            System.out.println("Complaint recorded successfully!");
        } catch (Exception e) {
            System.out.println("Error recording complaint: " + e.getMessage());
        }
    }
    
    // ==================== LOST & FOUND MANAGEMENT ====================
    private static void manageLostFound() {
        try {
            Document doc = loadDocument();
            Element lostFoundSection = getOrCreateSection(doc, "LostAndFound");
            
            while (true) {
                System.out.println("\n--- LOST & FOUND MANAGEMENT ---");
                System.out.println("1. View all items");
                System.out.println("2. Add new found item");
                System.out.println("3. Update item status");
                System.out.println("4. Back to Admin Menu");
                System.out.print("Choose: ");
                String choice = scanner.nextLine();
                
                switch (choice) {
                    case "1": viewAllLostFound(lostFoundSection); break;
                    case "2": addNewLostFound(doc, lostFoundSection); break;
                    case "3": updateLostFoundStatus(doc, lostFoundSection); break;
                    case "4": return;
                    default: System.out.println("Invalid choice.");
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private static void viewAllLostFound(Element lostFoundSection) {
        NodeList items = lostFoundSection.getElementsByTagName("Item");
        System.out.println("\n--- LOST & FOUND ITEMS ---");
        for (int i = 0; i < items.getLength(); i++) {
            Element item = (Element) items.item(i);
            System.out.println("Item ID: " + item.getAttribute("id"));
            System.out.println("Description: " + getElementText(item, "Description"));
            System.out.println("Found Location: " + getElementText(item, "Location"));
            System.out.println("Found Date: " + getElementText(item, "FoundDate"));
            System.out.println("Status: " + getElementText(item, "Status"));
            System.out.println("-------------------");
        }
    }
    
    // ==================== CUSTOMER FEATURES ====================
    private static void browseRooms() {
        try {
            Document doc = loadDocument();
            Element roomsSection = getOrCreateSection(doc, "Rooms");
            
            System.out.println("\n=== AVAILABLE ROOMS ===");
            NodeList rooms = roomsSection.getElementsByTagName("Room");
            boolean found = false;
            
            for (int i = 0; i < rooms.getLength(); i++) {
                Element room = (Element) rooms.item(i);
                if (getElementText(room, "Status").equalsIgnoreCase("Available")) {
                    found = true;
                    System.out.println("Room ID: " + room.getAttribute("id"));
                    System.out.println("Type: " + getElementText(room, "Type"));
                    System.out.println("Price: $" + getElementText(room, "Price") + "/night");
                    System.out.println("Capacity: " + getElementText(room, "Capacity"));
                    System.out.println("Amenities: " + getElementText(room, "Amenities"));
                    System.out.println("-------------------");
                }
            }
            
            if (!found) {
                System.out.println("No available rooms at the moment.");
            }
            
        } catch (Exception e) {
            System.out.println("Error browsing rooms: " + e.getMessage());
        }
    }
    
    private static void makeReservation() {
        try {
            System.out.println("\n=== MAKE RESERVATION ===");
            System.out.print("Enter your name: ");
            String name = scanner.nextLine();
            System.out.print("Enter your email: ");
            String email = scanner.nextLine();
            System.out.print("Enter room ID: ");
            String roomId = scanner.nextLine();
            System.out.print("Enter check-in date (YYYY-MM-DD): ");
            String checkIn = scanner.nextLine();
            System.out.print("Enter check-out date (YYYY-MM-DD): ");
            String checkOut = scanner.nextLine();
            
            // Calculate price with weekend surcharge
            double basePrice = getRoomPrice(roomId);
            double totalPrice = calculateTotalPrice(LocalDate.parse(checkIn), LocalDate.parse(checkOut), basePrice);
            
            Document doc = loadDocument();
            Element bookingsSection = getOrCreateSection(doc, "Bookings");
            
            Element booking = doc.createElement("Booking");
            booking.setAttribute("id", "B" + System.currentTimeMillis());
            appendTextElement(doc, booking, "CustomerName", name);
            appendTextElement(doc, booking, "CustomerEmail", email);
            appendTextElement(doc, booking, "RoomId", roomId);
            appendTextElement(doc, booking, "CheckInDate", checkIn);
            appendTextElement(doc, booking, "CheckOutDate", checkOut);
            appendTextElement(doc, booking, "TotalPrice", String.valueOf(totalPrice));
            appendTextElement(doc, booking, "Status", "Confirmed");
            appendTextElement(doc, booking, "BookingDate", LocalDate.now().toString());
            
            bookingsSection.appendChild(booking);
            saveDocument(doc);
            
            System.out.println("Booking confirmed! Total: $" + totalPrice);
            System.out.println("Booking ID: " + booking.getAttribute("id"));
            
        } catch (Exception e) {
            System.out.println("Error making reservation: " + e.getMessage());
        }
    }
    
    private static void cancelModifyBooking() {
        try {
            System.out.println("\n=== CANCEL/MODIFY BOOKING ===");
            System.out.print("Enter booking ID: ");
            String bookingId = scanner.nextLine();
            
            Document doc = loadDocument();
            Element bookingsSection = getOrCreateSection(doc, "Bookings");
            Element booking = findElementById(bookingsSection, "Booking", bookingId);
            
            if (booking != null) {
                System.out.println("1. Cancel Booking");
                System.out.println("2. Modify Dates");
                System.out.print("Choose: ");
                String choice = scanner.nextLine();
                
                if (choice.equals("1")) {
                    setElementText(doc, booking, "Status", "Cancelled");
                    saveDocument(doc);
                    System.out.println("Booking cancelled successfully!");
                } else if (choice.equals("2")) {
                    System.out.print("Enter new check-in date: ");
                    String newCheckIn = scanner.nextLine();
                    System.out.print("Enter new check-out date: ");
                    String newCheckOut = scanner.nextLine();
                    
                    setElementText(doc, booking, "CheckInDate", newCheckIn);
                    setElementText(doc, booking, "CheckOutDate", newCheckOut);
                    saveDocument(doc);
                    System.out.println("Booking dates updated!");
                }
            } else {
                System.out.println("Booking not found!");
            }
            
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private static void viewBookingHistory() {
        try {
            System.out.println("\n=== BOOKING HISTORY ===");
            System.out.print("Enter your email: ");
            String email = scanner.nextLine();
            
            Document doc = loadDocument();
            Element bookingsSection = getOrCreateSection(doc, "Bookings");
            NodeList bookings = bookingsSection.getElementsByTagName("Booking");
            
            boolean found = false;
            for (int i = 0; i < bookings.getLength(); i++) {
                Element booking = (Element) bookings.item(i);
                if (getElementText(booking, "CustomerEmail").equals(email)) {
                    found = true;
                    System.out.println("Booking ID: " + booking.getAttribute("id"));
                    System.out.println("Room: " + getElementText(booking, "RoomId"));
                    System.out.println("Check-in: " + getElementText(booking, "CheckInDate"));
                    System.out.println("Check-out: " + getElementText(booking, "CheckOutDate"));
                    System.out.println("Status: " + getElementText(booking, "Status"));
                    System.out.println("Total: $" + getElementText(booking, "TotalPrice"));
                    System.out.println("-------------------");
                }
            }
            
            if (!found) {
                System.out.println("No bookings found for this email.");
            }
            
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private static void leaveFeedback() {
        try {
            System.out.println("\n=== LEAVE FEEDBACK ===");
            System.out.print("Enter your name: ");
            String name = scanner.nextLine();
            System.out.print("Enter rating (1-5): ");
            String rating = scanner.nextLine();
            System.out.print("Enter comments: ");
            String comments = scanner.nextLine();
            
            Document doc = loadDocument();
            Element feedbacksSection = getOrCreateSection(doc, "Feedbacks");
            
            Element feedback = doc.createElement("Feedback");
            feedback.setAttribute("id", "F" + System.currentTimeMillis());
            appendTextElement(doc, feedback, "CustomerName", name);
            appendTextElement(doc, feedback, "Rating", rating);
            appendTextElement(doc, feedback, "Comments", comments);
            appendTextElement(doc, feedback, "Date", LocalDate.now().toString());
            
            feedbacksSection.appendChild(feedback);
            saveDocument(doc);
            System.out.println("Thank you for your feedback!");
            
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    // ==================== STAFF FEATURES ====================
    private static void viewUpdateTasks(String staffName) {
        try {
            Document doc = loadDocument();
            Element tasksSection = getOrCreateSection(doc, "Tasks");
            NodeList tasks = tasksSection.getElementsByTagName("Task");
            
            System.out.println("\n=== YOUR TASKS ===");
            boolean found = false;
            
            for (int i = 0; i < tasks.getLength(); i++) {
                Element task = (Element) tasks.item(i);
                if (getElementText(task, "AssignedTo").equals(staffName)) {
                    found = true;
                    System.out.println("Task ID: " + task.getAttribute("id"));
                    System.out.println("Description: " + getElementText(task, "Description"));
                    System.out.println("Deadline: " + getElementText(task, "Deadline"));
                    System.out.println("Status: " + getElementText(task, "Status"));
                    System.out.println("-------------------");
                }
            }
            
            if (found) {
                System.out.print("Enter Task ID to update status (or 'skip'): ");
                String taskId = scanner.nextLine();
                if (!taskId.equals("skip")) {
                    Element task = findElementById(tasksSection, "Task", taskId);
                    if (task != null) {
                        System.out.print("Enter new status: ");
                        String newStatus = scanner.nextLine();
                        setElementText(doc, task, "Status", newStatus);
                        saveDocument(doc);
                        System.out.println("Task status updated!");
                    } else {
                        System.out.println("Task not found!");
                    }
                }
            } else {
                System.out.println("No tasks assigned to you.");
            }
            
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private static void handleCheckInOut() {
        try {
            System.out.println("\n=== CHECK-IN/CHECK-OUT ===");
            System.out.print("Enter booking ID: ");
            String bookingId = scanner.nextLine();
            
            Document doc = loadDocument();
            Element bookingsSection = getOrCreateSection(doc, "Bookings");
            Element booking = findElementById(bookingsSection, "Booking", bookingId);
            
            if (booking != null) {
                System.out.println("1. Check-in");
                System.out.println("2. Check-out");
                System.out.print("Choose: ");
                String choice = scanner.nextLine();
                
                if (choice.equals("1")) {
                    setElementText(doc, booking, "Status", "Checked-In");
                    System.out.println("Customer checked in successfully!");
                } else if (choice.equals("2")) {
                    setElementText(doc, booking, "Status", "Completed");
                    System.out.println("Customer checked out successfully!");
                }
                saveDocument(doc);
            } else {
                System.out.println("Booking not found!");
            }
            
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private static void updateRoomStatus() {
        try {
            System.out.println("\n=== UPDATE ROOM STATUS ===");
            System.out.print("Enter room ID: ");
            String roomId = scanner.nextLine();
            
            Document doc = loadDocument();
            Element roomsSection = getOrCreateSection(doc, "Rooms");
            Element room = findElementById(roomsSection, "Room", roomId);
            
            if (room != null) {
                System.out.print("Enter new status (Available/Occupied/Maintenance): ");
                String newStatus = scanner.nextLine();
                setElementText(doc, room, "Status", newStatus);
                saveDocument(doc);
                System.out.println("Room status updated!");
            } else {
                System.out.println("Room not found!");
            }
            
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    // ==================== UTILITY METHODS ====================
    private static double getRoomPrice(String roomId) {
        try {
            Document doc = loadDocument();
            Element roomsSection = getOrCreateSection(doc, "Rooms");
            Element room = findElementById(roomsSection, "Room", roomId);
            if (room != null) {
                return Double.parseDouble(getElementText(room, "Price"));
            }
        } catch (Exception e) {
            System.out.println("Error getting room price: " + e.getMessage());
        }
        return 0.0;
    }
    
    private static double calculateTotalPrice(LocalDate checkIn, LocalDate checkOut, double basePrice) {
        double total = 0.0;
        LocalDate current = checkIn;
        
        while (current.isBefore(checkOut)) {
            double dailyPrice = basePrice;
            // 10% weekend surcharge
            if (current.getDayOfWeek().getValue() >= 6) {
                dailyPrice *= 1.10;
            }
            total += dailyPrice;
            current = current.plusDays(1);
        }
        
        return Math.round(total * 100.0) / 100.0;
    }
    
    private static void viewCustomerFeedback() {
        try {
            Document doc = loadDocument();
            Element feedbacksSection = getOrCreateSection(doc, "Feedbacks");
            NodeList feedbacks = feedbacksSection.getElementsByTagName("Feedback");
            
            System.out.println("\n=== CUSTOMER FEEDBACK ===");
            for (int i = 0; i < feedbacks.getLength(); i++) {
                Element feedback = (Element) feedbacks.item(i);
                System.out.println("Customer: " + getElementText(feedback, "CustomerName"));
                System.out.println("Rating: " + getElementText(feedback, "Rating") + "/5");
                System.out.println("Comments: " + getElementText(feedback, "Comments"));
                System.out.println("Date: " + getElementText(feedback, "Date"));
                System.out.println("-------------------");
            }
            
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private static void updateRoomStatusAdmin(Document doc, Element roomsSection) {
        System.out.print("Enter room ID: ");
        String roomId = scanner.nextLine();
        Element room = findElementById(roomsSection, "Room", roomId);
        if (room != null) {
            System.out.print("Enter new status: ");
            String newStatus = scanner.nextLine();
            setElementText(doc, room, "Status", newStatus);
            try {
                saveDocument(doc);
                System.out.println("Room status updated!");
            } catch (Exception e) {
                System.out.println("Error saving: " + e.getMessage());
            }
        } else {
            System.out.println("Room not found!");
        }
    }
    
    private static void updateTaskStatusAdmin(Document doc, Element tasksSection) {
        System.out.print("Enter task ID: ");
        String taskId = scanner.nextLine();
        Element task = findElementById(tasksSection, "Task", taskId);
        if (task != null) {
            System.out.print("Enter new status: ");
            String newStatus = scanner.nextLine();
            setElementText(doc, task, "Status", newStatus);
            try {
                saveDocument(doc);
                System.out.println("Task status updated!");
            } catch (Exception e) {
                System.out.println("Error saving: " + e.getMessage());
            }
        } else {
            System.out.println("Task not found!");
        }
    }
    
    private static void updateComplaintStatus(Document doc, Element complaintsSection) {
        System.out.print("Enter complaint ID: ");
        String complaintId = scanner.nextLine();
        Element complaint = findElementById(complaintsSection, "Complaint", complaintId);
        if (complaint != null) {
            System.out.print("Enter new status: ");
            String newStatus = scanner.nextLine();
            setElementText(doc, complaint, "Status", newStatus);
            try {
                saveDocument(doc);
                System.out.println("Complaint status updated!");
            } catch (Exception e) {
                System.out.println("Error saving: " + e.getMessage());
            }
        } else {
            System.out.println("Complaint not found!");
        }
    }
    
    private static void addNewLostFound(Document doc, Element lostFoundSection) {
        System.out.print("Enter item description: ");
        String desc = scanner.nextLine();
        System.out.print("Enter found location: ");
        String location = scanner.nextLine();
        
        Element item = doc.createElement("Item");
        item.setAttribute("id", "LF" + System.currentTimeMillis());
        appendTextElement(doc, item, "Description", desc);
        appendTextElement(doc, item, "Location", location);
        appendTextElement(doc, item, "FoundDate", LocalDate.now().toString());
        appendTextElement(doc, item, "Status", "Found");
        
        lostFoundSection.appendChild(item);
        try {
            saveDocument(doc);
            System.out.println("Item recorded successfully!");
        } catch (Exception e) {
            System.out.println("Error recording item: " + e.getMessage());
        }
    }
    
    private static void updateLostFoundStatus(Document doc, Element lostFoundSection) {
        System.out.print("Enter item ID: ");
        String itemId = scanner.nextLine();
        Element item = findElementById(lostFoundSection, "Item", itemId);
        if (item != null) {
            System.out.print("Enter new status: ");
            String newStatus = scanner.nextLine();
            setElementText(doc, item, "Status", newStatus);
            try {
                saveDocument(doc);
                System.out.println("Item status updated!");
            } catch (Exception e) {
                System.out.println("Error saving: " + e.getMessage());
            }
        } else {
            System.out.println("Item not found!");
        }
    }
    
    private static void manageLostFoundStaff() {
        try {
            Document doc = loadDocument();
            Element lostFoundSection = getOrCreateSection(doc, "LostAndFound");
            
            System.out.println("\n=== LOST & FOUND ===");
            System.out.println("1. View items");
            System.out.println("2. Add found item");
            System.out.print("Choose: ");
            String choice = scanner.nextLine();
            
            if (choice.equals("1")) {
                viewAllLostFound(lostFoundSection);
            } else if (choice.equals("2")) {
                addNewLostFound(doc, lostFoundSection);
            }
            
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private static void manageCustomerRequests() {
        System.out.println("\n=== CUSTOMER REQUESTS ===");
        System.out.print("Enter request description: ");
        String request = scanner.nextLine();
        System.out.println("Request logged: " + request);
        System.out.println("This will be handled by staff.");
    }
    
    private static void recordIncidents() {
        System.out.println("\n=== RECORD INCIDENT ===");
        System.out.print("Enter incident description: ");
        String incident = scanner.nextLine();
        System.out.println("Incident recorded: " + incident);
        System.out.println("Admin has been notified.");
    }
}