import java.util.*;

class Contact {
    String name;
    String phone;
    String email;
    String category;

    Contact(String name, String phone, String email, String category) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.category = category;
    }

    public String toString() {
        return "Name: " + name + " | Phone: " + phone + " | Email: " + email + " | Category: " + category;
    }
}

class BSTNode {
    Contact contact;
    BSTNode left, right;

    BSTNode(Contact contact) {
        this.contact = contact;
        this.left = null;
        this.right = null;
    }
}

class BST {
    BSTNode root;

    BST() {
        root = null;
    }

    BSTNode insert(BSTNode node, Contact contact) {
        if (node == null) return new BSTNode(contact);
        if (contact.name.compareToIgnoreCase(node.contact.name) < 0)
            node.left = insert(node.left, contact);
        else if (contact.name.compareToIgnoreCase(node.contact.name) > 0)
            node.right = insert(node.right, contact);
        return node;
    }

    void insert(Contact contact) {
        root = insert(root, contact);
    }

    void inorder(BSTNode node) {
        if (node == null) return;
        inorder(node.left);
        System.out.println("  " + node.contact);
        inorder(node.right);
    }

    void displaySorted() {
        if (root == null) {
            System.out.println("  No contacts to display.");
            return;
        }
        inorder(root);
    }

    BSTNode delete(BSTNode node, String name) {
        if (node == null) return null;
        int cmp = name.compareToIgnoreCase(node.contact.name);
        if (cmp < 0)
            node.left = delete(node.left, name);
        else if (cmp > 0)
            node.right = delete(node.right, name);
        else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            BSTNode minNode = node.right;
            while (minNode.left != null) minNode = minNode.left;
            node.contact = minNode.contact;
            node.right = delete(node.right, minNode.contact.name);
        }
        return node;
    }

    void delete(String name) {
        root = delete(root, name);
    }
}

class CallHistoryNode {
    String record;
    CallHistoryNode next;

    CallHistoryNode(String record) {
        this.record = record;
        this.next = null;
    }
}

class CallHistory {
    CallHistoryNode head;

    CallHistory() {
        head = null;
    }

    void addCall(String record) {
        CallHistoryNode newNode = new CallHistoryNode(record);
        if (head == null) {
            head = newNode;
        } else {
            CallHistoryNode temp = head;
            while (temp.next != null) temp = temp.next;
            temp.next = newNode;
        }
    }

    void displayHistory() {
        if (head == null) {
            System.out.println("  No call history.");
            return;
        }
        CallHistoryNode temp = head;
        int count = 1;
        while (temp != null) {
            System.out.println("  " + count + ". " + temp.record);
            temp = temp.next;
            count++;
        }
    }
}

class CategoryTreeNode {
    String categoryName;
    ArrayList<String> contacts;
    ArrayList<CategoryTreeNode> children;

    CategoryTreeNode(String categoryName) {
        this.categoryName = categoryName;
        this.contacts = new ArrayList<>();
        this.children = new ArrayList<>();
    }
}

class CategoryTree {
    CategoryTreeNode root;

    CategoryTree() {
        root = new CategoryTreeNode("All Contacts");
        root.children.add(new CategoryTreeNode("Family"));
        root.children.add(new CategoryTreeNode("Friends"));
        root.children.add(new CategoryTreeNode("Work"));
        root.children.add(new CategoryTreeNode("Favorites"));
        root.children.add(new CategoryTreeNode("Other"));
    }

    void addToCategory(String category, String contactName) {
        for (CategoryTreeNode child : root.children) {
            if (child.categoryName.equalsIgnoreCase(category)) {
                child.contacts.add(contactName);
                return;
            }
        }
        CategoryTreeNode newCat = new CategoryTreeNode(category);
        newCat.contacts.add(contactName);
        root.children.add(newCat);
    }

    void removeFromCategory(String category, String contactName) {
        for (CategoryTreeNode child : root.children) {
            if (child.categoryName.equalsIgnoreCase(category)) {
                child.contacts.remove(contactName);
                return;
            }
        }
    }

    void display() {
        System.out.println("  " + root.categoryName);
        for (CategoryTreeNode child : root.children) {
            System.out.println("    [" + child.categoryName + "]");
            if (child.contacts.isEmpty()) {
                System.out.println("      (empty)");
            } else {
                for (String c : child.contacts) {
                    System.out.println("      - " + c);
                }
            }
        }
    }
}

class ContactBook {
    ArrayList<Contact> contactList;
    HashMap<String, Contact> contactMap;
    BST bst;
    Stack<Contact> undoStack;
    CallHistory callHistory;
    CategoryTree categoryTree;

    ContactBook() {
        contactList = new ArrayList<>();
        contactMap = new HashMap<>();
        bst = new BST();
        undoStack = new Stack<>();
        callHistory = new CallHistory();
        categoryTree = new CategoryTree();
    }

    void addContact(String name, String phone, String email, String category) {
        if (contactMap.containsKey(name.toLowerCase())) {
            System.out.println("  [ERROR] Contact with this name already exists.");
            return;
        }
        Contact contact = new Contact(name, phone, email, category);
        contactList.add(contact);
        contactMap.put(name.toLowerCase(), contact);
        bst.insert(contact);
        categoryTree.addToCategory(category, name);
        System.out.println("  [SUCCESS] Contact added: " + name);
    }

    void deleteContact(String name) {
        Contact contact = contactMap.get(name.toLowerCase());
        if (contact == null) {
            System.out.println("  [ERROR] Contact not found.");
            return;
        }
        contactList.remove(contact);
        contactMap.remove(name.toLowerCase());
        bst.delete(name);
        categoryTree.removeFromCategory(contact.category, name);
        undoStack.push(contact);
        System.out.println("  [SUCCESS] Contact deleted. You can undo this action.");
    }

    void undoDelete() {
        if (undoStack.isEmpty()) {
            System.out.println("  [INFO] Nothing to undo.");
            return;
        }
        Contact contact = undoStack.pop();
        contactList.add(contact);
        contactMap.put(contact.name.toLowerCase(), contact);
        bst.insert(contact);
        categoryTree.addToCategory(contact.category, contact.name);
        System.out.println("  [SUCCESS] Contact restored: " + contact.name);
    }

    void searchContact(String name) {
        Contact contact = contactMap.get(name.toLowerCase());
        if (contact != null) {
            System.out.println("  [FOUND] " + contact);
        } else {
            System.out.println("  [NOT FOUND] No contact with name: " + name);
        }
    }

    void updateContact(String name, String newPhone, String newEmail) {
        Contact contact = contactMap.get(name.toLowerCase());
        if (contact == null) {
            System.out.println("  [ERROR] Contact not found.");
            return;
        }
        contact.phone = newPhone;
        contact.email = newEmail;
        System.out.println("  [SUCCESS] Contact updated: " + name);
    }

    void displayAll() {
        if (contactList.isEmpty()) {
            System.out.println("  No contacts available.");
            return;
        }
        System.out.println("  = ALL CONTACTS =");
        for (Contact c : contactList) {
            System.out.println("  " + c);
        }

    }

    void displaySorted() {
        System.out.println("  = CONTACTS (A-Z) =");
        bst.displaySorted();
    }

    void logCall(String name) {
        Contact contact = contactMap.get(name.toLowerCase());
        if (contact == null) {
            System.out.println("  [ERROR] Contact not found.");
            return;
        }
        callHistory.addCall("Called: " + contact.name + " (" + contact.phone + ")");
        System.out.println("  [SUCCESS] Call logged for: " + name);
    }

    void displayCallHistory() {
        System.out.println("  = CALL HISTORY =");
        callHistory.displayHistory();
    }

    void displayCategories() {
        System.out.println("  = CATEGORIES =");
        categoryTree.display();
    }
}

public class Main {

    static void printMenu() {

        System.out.println("          DIGITAL CONTACT BOOK          ");
        System.out.println("     Ateeb Ahmad Gillani | L1F24BSSE0292");
        System.out.println("    1. Add Contact                      ");
        System.out.println("    2. Delete Contact                   ");
        System.out.println("    3. Undo Delete                      ");
        System.out.println("    4. Search Contact                   ");
        System.out.println("    5. Update Contact                   ");
        System.out.println("    6. Display All Contacts             ");
        System.out.println("    7. Display Contacts A-Z (BST)       ");
        System.out.println("    8. Log a Call                       ");
        System.out.println("    9. View Call History                ");
        System.out.println("    10. View Categories (Tree)          ");
        System.out.println("    11. Exit                            ");
        System.out.print("  Enter choice: ");
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ContactBook book = new ContactBook();


        System.out.println("       DIGITAL CONTACT BOOK          ");
        System.out.println("       DSA Project - Section D-8     ");

        int choice = 0;
        while (choice != 11) {
            printMenu();
            try {
                choice = sc.nextInt();
                sc.nextLine();
            } catch (InputMismatchException e) {
                sc.nextLine();
                System.out.println("  [ERROR] Invalid input. Enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.print("  Enter Name: ");
                    String name = sc.nextLine().trim();
                    System.out.print("  Enter Phone: ");
                    String phone = sc.nextLine().trim();
                    System.out.print("  Enter Email: ");
                    String email = sc.nextLine().trim();
                    System.out.print("  Enter Category (Family/Friends/Work/Favorites/Other): ");
                    String category = sc.nextLine().trim();
                    book.addContact(name, phone, email, category);
                    break;

                case 2:
                    System.out.print("  Enter Name to delete: ");
                    String delName = sc.nextLine().trim();
                    book.deleteContact(delName);
                    break;

                case 3:
                    book.undoDelete();
                    break;

                case 4:
                    System.out.print("  Enter Name to search: ");
                    String searchName = sc.nextLine().trim();
                    book.searchContact(searchName);
                    break;

                case 5:
                    System.out.print("  Enter Name to update: ");
                    String updateName = sc.nextLine().trim();
                    System.out.print("  Enter New Phone: ");
                    String newPhone = sc.nextLine().trim();
                    System.out.print("  Enter New Email: ");
                    String newEmail = sc.nextLine().trim();
                    book.updateContact(updateName, newPhone, newEmail);
                    break;

                case 6:
                    book.displayAll();
                    break;

                case 7:
                    book.displaySorted();
                    break;

                case 8:
                    System.out.print("  Enter Name to log call: ");
                    String callName = sc.nextLine().trim();
                    book.logCall(callName);
                    break;

                case 9:
                    book.displayCallHistory();
                    break;

                case 10:
                    book.displayCategories();
                    break;

                case 11:
                    System.out.println("\n  Thank you for using Digital Contact Book!");
                    System.out.println("  Ateeb Ahmad Gillani | L1F24BSSE0292 | Section D-8\n");
                    break;

                default:
                    System.out.println("  [ERROR] Invalid choice. Select 1-11.");
            }
        }
        sc.close();
    }
}