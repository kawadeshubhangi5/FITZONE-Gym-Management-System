package gymmanagement;

import java.util.Scanner;

public class GymManagementSystem {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        int choice = 0;

        do {
            System.out.println("\n===== GYM MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Member");
            System.out.println("2. View Members");
            System.out.println("3. Search Member");
            System.out.println("4. Update Member");
            System.out.println("5. Delete Member");
            System.out.println("6. Record Payment");
            System.out.println("7. Add Membership Plan");
            System.out.println("8. View Membership Plans");
            System.out.println("9. Exit");
            System.out.print("Enter your choice: ");

            String input = sc.nextLine().trim();
            
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number from 1 to 9.");
                continue;
            }
            
            switch (choice) {

                case 1:
                    MemberManagement.main(new String[0]);
                    break;

                case 2:
                    ViewMembers.main(new String[0]);
                    break;

                case 3:
                    SearchMember.main(new String[0]);
                    break;

                case 4:
                    UpdateMember.main(new String[0]);
                    break;

                case 5:
                    DeleteMember.main(new String[0]);
                    break;

                case 6:
                    PaymentManagement.main(new String[0]);
                    break;

                case 7:
                    PlanManagement.main(new String[0]);
                    break;

                case 8:
                    ViewPlans.main(new String[0]);
                    break;

                case 9:
                    System.out.println("Thank you for using Gym Management System!");
                    break;

                default:
                    System.out.println("Invalid choice! Try again.");
            }

        } while (choice != 9);

        sc.close();
    }
}
