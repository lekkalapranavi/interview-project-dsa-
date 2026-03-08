import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import java.util.Scanner;

// ============================================================
//  InterviewEdge — Smart Interview Prep (Single File Version)
//  DSA: ArrayList, LinkedList, Stack, Queue, HashMap,
//       Merge Sort, Bubble Sort, Linear Search, Binary Search
//
//  HOW TO RUN:
//    javac InterviewEdge.java
//    java InterviewEdge
// ============================================================

public class InterviewEdge {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        DataStore.init();

        System.out.println("\n+==========================================+");
        System.out.println("|   InterviewEdge - Smart Interview Prep   |");
        System.out.println("+==========================================+\n");

        AuthManager auth = new AuthManager(sc);
        auth.showAuthMenu();

        NavigationManager nav = new NavigationManager(sc);
        nav.run();

        sc.close();
    }
}

// ============================================================
//  MODEL: Question
// ============================================================
class Question {
    private int id;
    private String text;
    private String[] options;
    private int correctIndex;
    private String category;
    private String difficulty;

    public Question(int id, String text, String[] options, int correctIndex, String category, String difficulty) {
        this.id = id;
        this.text = text;
        this.options = options;
        this.correctIndex = correctIndex;
        this.category = category;
        this.difficulty = difficulty;
    }

    public int getId()           { return id; }
    public String getText()      { return text; }
    public String[] getOptions() { return options; }
    public int getCorrectIndex() { return correctIndex; }
    public String getCategory()  { return category; }
    public String getDifficulty(){ return difficulty; }
}

// ============================================================
//  MODEL: HRQuestion
// ============================================================
class HRQuestion {
    private String question, answer, tip, category;

    public HRQuestion(String question, String answer, String tip, String category) {
        this.question = question;
        this.answer   = answer;
        this.tip      = tip;
        this.category = category;
    }

    public String getQuestion() { return question; }
    public String getAnswer()   { return answer; }
    public String getTip()      { return tip; }
    public String getCategory() { return category; }
}

// ============================================================
//  MODEL: User
// ============================================================
class User {
    private String name, email, password;
    private int testsAttempted, totalScore;
    private boolean isGuest;

    public User(String name, String email, String password) {
        this.name = name; this.email = email; this.password = password;
        this.isGuest = false;
    }
    public User(String guestName) {
        this.name = guestName; this.email = "guest"; this.password = "";
        this.isGuest = true;
    }

    public String getName()         { return name; }
    public String getEmail()        { return email; }
    public String getPassword()     { return password; }
    public int getTestsAttempted()  { return testsAttempted; }
    public boolean isGuest()        { return isGuest; }

    public void recordTest(int score) { testsAttempted++; totalScore += score; }
    public double getAvgScore() {
        return testsAttempted == 0 ? 0 : (double) totalScore / testsAttempted;
    }
}

// ============================================================
//  DSA: STACK (LIFO) — used for undo last MCQ answer
// ============================================================
class Stack<T> {
    private Object[] data;
    private int top, capacity;

    public Stack(int capacity) {
        this.capacity = capacity;
        this.data = new Object[capacity];
        this.top = -1;
    }

    public void push(T item) { if (top < capacity - 1) data[++top] = item; }

    @SuppressWarnings("unchecked")
    public T pop() {
        if (isEmpty()) throw new RuntimeException("Stack is empty");
        return (T) data[top--];
    }

    public boolean isEmpty() { return top == -1; }
    public int size()        { return top + 1; }
}

// ============================================================
//  DSA: QUEUE (FIFO) — used to serve MCQ questions in order
// ============================================================
class Queue<T> {
    private java.util.LinkedList<T> list = new java.util.LinkedList<>();

    public void enqueue(T item) { list.addLast(item); }

    public T dequeue() {
        if (isEmpty()) throw new RuntimeException("Queue is empty");
        return list.removeFirst();
    }

    public boolean isEmpty() { return list.isEmpty(); }
    public int size()        { return list.size(); }
}

// ============================================================
//  DSA: DOUBLY LINKED LIST — used for screen navigation history
// ============================================================
class NavLinkedList {
    private static class Node {
        String data;
        Node next, prev;
        Node(String data) { this.data = data; }
    }

    private Node head, tail, current;
    private int size;

    public void add(String data) {
        Node node = new Node(data);
        if (head == null) {
            head = tail = current = node;
        } else {
            if (current != tail) { current.next = null; tail = current; }
            tail.next = node;
            node.prev = tail;
            tail = node;
            current = tail;
        }
        size++;
    }

    public String goBack() {
        if (current != null && current.prev != null) {
            current = current.prev;
            return current.data;
        }
        return current != null ? current.data : null;
    }

    public boolean canGoBack() { return current != null && current.prev != null; }
    public int size()          { return size; }
}

// ============================================================
//  DSA: SORTING — Bubble Sort + Merge Sort by difficulty
// ============================================================
class Sorter {
    private static int rank(String d) {
        if (d.equals("EASY"))   return 0;
        if (d.equals("MEDIUM")) return 1;
        if (d.equals("HARD"))   return 2;
        return 0;
    }

    // Bubble Sort O(n^2)
    public static ArrayList<Question> bubbleSort(ArrayList<Question> list) {
        ArrayList<Question> arr = new ArrayList<>(list);
        int n = arr.size();
        for (int i = 0; i < n - 1; i++)
            for (int j = 0; j < n - i - 1; j++)
                if (rank(arr.get(j).getDifficulty()) > rank(arr.get(j+1).getDifficulty())) {
                    Question tmp = arr.get(j); arr.set(j, arr.get(j+1)); arr.set(j+1, tmp);
                }
        return arr;
    }

    // Merge Sort O(n log n)
    public static ArrayList<Question> mergeSort(ArrayList<Question> list) {
        if (list.size() <= 1) return list;
        int mid = list.size() / 2;
        ArrayList<Question> left  = mergeSort(new ArrayList<>(list.subList(0, mid)));
        ArrayList<Question> right = mergeSort(new ArrayList<>(list.subList(mid, list.size())));
        return merge(left, right);
    }

    private static ArrayList<Question> merge(ArrayList<Question> left, ArrayList<Question> right) {
        ArrayList<Question> res = new ArrayList<>();
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            if (rank(left.get(i).getDifficulty()) <= rank(right.get(j).getDifficulty()))
                res.add(left.get(i++));
            else
                res.add(right.get(j++));
        }
        while (i < left.size())  res.add(left.get(i++));
        while (j < right.size()) res.add(right.get(j++));
        return res;
    }
}

// ============================================================
//  DSA: SEARCHING — Linear Search + Binary Search
// ============================================================
class Searcher {
    // Linear Search O(n) — keyword search in HR questions
    public static ArrayList<HRQuestion> linearSearch(ArrayList<HRQuestion> list, String keyword) {
        ArrayList<HRQuestion> results = new ArrayList<>();
        String kw = keyword.toLowerCase();
        for (HRQuestion q : list)
            if (q.getQuestion().toLowerCase().contains(kw) ||
                q.getAnswer().toLowerCase().contains(kw)   ||
                q.getTip().toLowerCase().contains(kw))
                results.add(q);
        return results;
    }

    // Binary Search O(log n) — find question by ID in sorted list
    public static Question binarySearchById(ArrayList<Question> sorted, int targetId) {
        int low = 0, high = sorted.size() - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            int midId = sorted.get(mid).getId();
            if (midId == targetId) return sorted.get(mid);
            else if (midId < targetId) low = mid + 1;
            else high = mid - 1;
        }
        return null;
    }
}

// ============================================================
//  DATA STORE — ArrayList + HashMap to hold all app data
// ============================================================
class DataStore {
    // DSA: ArrayList for MCQ questions and tips
    public static ArrayList<Question>  questions = new ArrayList<>();
    public static ArrayList<String>    tips      = new ArrayList<>();

    // DSA: HashMap (Hashing) — category -> list of HR questions / scenarios
    public static HashMap<String, ArrayList<HRQuestion>> hrData    = new HashMap<>();
    public static HashMap<String, ArrayList<String>>     scenarios = new HashMap<>();

    public static void init() {
        loadMCQ();
        loadHR();
        loadTips();
        loadScenarios();
    }

    private static void loadMCQ() {
        // --- Aptitude ---
        questions.add(new Question(1,
            "If a train travels 60 km in 1 hour, how far in 2.5 hours?",
            new String[]{"A) 120 km","B) 150 km","C) 180 km","D) 200 km"}, 1, "Aptitude","EASY"));
        questions.add(new Question(2,
            "Next number in: 2, 6, 12, 20, 30, ?",
            new String[]{"A) 40","B) 42","C) 44","D) 46"}, 1, "Aptitude","MEDIUM"));
        questions.add(new Question(3,
            "A man sells at 20% profit. CP = Rs.500. What is SP?",
            new String[]{"A) Rs.550","B) Rs.580","C) Rs.600","D) Rs.620"}, 2, "Aptitude","EASY"));
        questions.add(new Question(4,
            "8 workers complete a job in 12 days. How long for 6 workers?",
            new String[]{"A) 14 days","B) 16 days","C) 18 days","D) 20 days"}, 1, "Aptitude","MEDIUM"));
        questions.add(new Question(5,
            "Average of 5 numbers is 20. Remove one, average becomes 18. What was removed?",
            new String[]{"A) 26","B) 28","C) 30","D) 32"}, 1, "Aptitude","HARD"));
        // --- Technical ---
        questions.add(new Question(6,
            "Which data structure uses LIFO order?",
            new String[]{"A) Queue","B) Stack","C) Array","D) LinkedList"}, 1, "Technical","EASY"));
        questions.add(new Question(7,
            "Time complexity of Binary Search?",
            new String[]{"A) O(n)","B) O(n^2)","C) O(log n)","D) O(n log n)"}, 2, "Technical","EASY"));
        questions.add(new Question(8,
            "Sorting algorithm with best average case O(n log n)?",
            new String[]{"A) Bubble Sort","B) Insertion Sort","C) Merge Sort","D) Selection Sort"}, 2, "Technical","MEDIUM"));
        questions.add(new Question(9,
            "What does OOP stand for?",
            new String[]{"A) Object Oriented Programming","B) Object Oriented Protocol","C) Operational Object Process","D) None"}, 0, "Technical","EASY"));
        questions.add(new Question(10,
            "Java keyword to prevent inheritance?",
            new String[]{"A) static","B) abstract","C) final","D) sealed"}, 2, "Technical","MEDIUM"));
        questions.add(new Question(11,
            "HashMap's average time complexity for get/put?",
            new String[]{"A) O(n)","B) O(log n)","C) O(1)","D) O(n^2)"}, 2, "Technical","MEDIUM"));
        questions.add(new Question(12,
            "Which is NOT a valid Java access modifier?",
            new String[]{"A) public","B) private","C) internal","D) protected"}, 2, "Technical","EASY"));
        // --- Reasoning ---
        questions.add(new Question(13,
            "ALL cats are animals. SOME animals are dogs. Therefore:",
            new String[]{"A) All cats are dogs","B) Some cats may be dogs","C) No cats are dogs","D) Cannot determine"}, 3, "Reasoning","MEDIUM"));
        questions.add(new Question(14,
            "Odd one out: Apple, Mango, Carrot, Banana",
            new String[]{"A) Apple","B) Mango","C) Carrot","D) Banana"}, 2, "Reasoning","EASY"));
        questions.add(new Question(15,
            "If GOOD is coded as 4996, then BAD is coded as?",
            new String[]{"A) 214","B) 221","C) 224","D) 241"}, 0, "Reasoning","HARD"));
    }

    private static void loadHR() {
        ArrayList<HRQuestion> intro = new ArrayList<>();
        intro.add(new HRQuestion("Tell me about yourself.",
            "Start with your current role, 2-3 key achievements, then connect to this opportunity. Keep it under 2 minutes.",
            "Use the Present-Past-Future formula for a structured, confident answer.", "Introduction"));
        intro.add(new HRQuestion("What are your greatest strengths?",
            "Pick 2-3 strengths relevant to the role. Give a specific example for each.",
            "Quantify your strengths — e.g., 'I improved team efficiency by 30%'.", "Introduction"));
        intro.add(new HRQuestion("What is your greatest weakness?",
            "Choose a real but non-critical weakness. Explain how you are actively working to improve it.",
            "Never say 'I'm a perfectionist' — it's overused and insincere.", "Introduction"));
        hrData.put("Introduction", intro);

        ArrayList<HRQuestion> behavioral = new ArrayList<>();
        behavioral.add(new HRQuestion("Tell me about a time you worked in a team.",
            "Use STAR. Focus on your specific contribution and how the team succeeded.",
            "Highlight collaboration and your role without overshadowing the team.", "Behavioral"));
        behavioral.add(new HRQuestion("Describe a time you faced a major challenge.",
            "Pick a real challenge. Explain steps to overcome it and what you learned.",
            "Interviewers want resilience and problem-solving — not perfection.", "Behavioral"));
        behavioral.add(new HRQuestion("Give an example of when you showed leadership.",
            "Leadership needs no title. Show initiative, accountability, and positive impact.",
            "Even small acts like mentoring a colleague count as leadership.", "Behavioral"));
        hrData.put("Behavioral", behavioral);

        ArrayList<HRQuestion> motivation = new ArrayList<>();
        motivation.add(new HRQuestion("Why do you want to work here?",
            "Research the company. Align your goals with their mission, culture, or products.",
            "Mention something specific — a product or value — to show you've done homework.", "Motivation"));
        motivation.add(new HRQuestion("Where do you see yourself in 5 years?",
            "Show ambition while being realistic. Align goals with company growth opportunities.",
            "Emphasize growth, learning, and contributing to the mission.", "Motivation"));
        hrData.put("Motivation", motivation);

        ArrayList<HRQuestion> situational = new ArrayList<>();
        situational.add(new HRQuestion("How do you handle working under pressure?",
            "Describe your prioritization method (e.g., breaking into milestones). Give a real example.",
            "Interviewers want to see a system, not just 'I stay calm'.", "Situational"));
        situational.add(new HRQuestion("Describe how you handled a conflict with a coworker.",
            "Show emotional intelligence. Describe how you listened and reached resolution.",
            "Focus on resolution and what you learned, not who was wrong.", "Situational"));
        hrData.put("Situational", situational);

        ArrayList<HRQuestion> closing = new ArrayList<>();
        closing.add(new HRQuestion("What are your salary expectations?",
            "Research market rates. Give a range based on your research and experience.",
            "Never be the first to give a number if you can avoid it.", "Closing"));
        closing.add(new HRQuestion("Do you have any questions for us?",
            "Always have 2-3 thoughtful questions ready about culture, growth, or team challenges.",
            "Asking good questions shows genuine interest and preparation.", "Closing"));
        hrData.put("Closing", closing);
    }

    private static void loadTips() {
        tips.add("Research 3 specific facts about the company before any interview.");
        tips.add("Practice answering out loud — not just in your head.");
        tips.add("Body language accounts for over 55% of first impressions.");
        tips.add("Send a thank-you email within 24 hours of every interview.");
        tips.add("Quantify your achievements: use numbers, %, and timeframes.");
        tips.add("Dress one level above the company's dress code for interviews.");
        tips.add("Arrive 10-15 minutes early — never late, never too early.");
    }

    private static void loadScenarios() {
        ArrayList<String> leadership = new ArrayList<>();
        leadership.add("You're leading a team project and two members have a serious disagreement.\n  Practice: 'How would you resolve this while keeping the project on track?' Use STAR.");
        leadership.add("Your manager assigns you a project with an unrealistic deadline.\n  Practice: 'Walk me through how you would handle this and communicate with your manager.'");
        scenarios.put("Leadership", leadership);

        ArrayList<String> teamwork = new ArrayList<>();
        teamwork.add("A colleague consistently misses deliverables affecting your work.\n  Practice: 'How do you address this without damaging the relationship?'");
        scenarios.put("Teamwork", teamwork);

        ArrayList<String> problem = new ArrayList<>();
        problem.add("Critical bug in production 30 mins before a major client demo.\n  Practice: 'Walk us through your exact thought process and steps.'");
        scenarios.put("Problem Solving", problem);

        ArrayList<String> initiative = new ArrayList<>();
        initiative.add("You notice an inefficient process nobody has complained about.\n  Practice: 'How would you approach proposing and implementing an improvement?'");
        scenarios.put("Initiative", initiative);

        ArrayList<String> failure = new ArrayList<>();
        failure.add("A project you led did not meet its goals.\n  Practice: 'Tell me about a professional failure and the most important lesson.'");
        scenarios.put("Failure", failure);
    }
}

// ============================================================
//  UTIL: Display helpers
// ============================================================
class Display {
    public static void header(String title) {
        String line = "=".repeat(48);
        System.out.println("\n+" + line + "+");
        int pad = (48 - title.length()) / 2;
        String padded = " ".repeat(Math.max(0, pad)) + title;
        System.out.printf("|%-48s|%n", padded);
        System.out.println("+" + line + "+\n");
    }
    public static void divider() { System.out.println("------------------------------------------------"); }
    public static void tip(String msg)     { System.out.println("  [TIP] " + msg); }
    public static void error(String msg)   { System.out.println("  [!] " + msg); }
    public static void info(String msg)    { System.out.println("  [i] " + msg); }
    public static void success(String msg) { System.out.println("  [OK] " + msg); }
}

// ============================================================
//  UTIL: AuthManager — HashMap hashing for user store
// ============================================================
class AuthManager {
    // DSA: HashMap — email -> User (O(1) lookup)
    private static HashMap<String, User> userStore = new HashMap<>();
    public static User currentUser = null;
    private Scanner sc;

    public AuthManager(Scanner sc) {
        this.sc = sc;
        userStore.put("demo@test.com", new User("Demo User", "demo@test.com", "demo123"));
    }

    public void showAuthMenu() {
        System.out.println("+==============================+");
        System.out.println("|        WELCOME BACK          |");
        System.out.println("+==============================+");
        System.out.println("  1. Sign In");
        System.out.println("  2. Sign Up");
        System.out.println("  3. Continue as Guest");
        System.out.print("\nChoose: ");
        String choice = sc.nextLine().trim();
        switch (choice) {
            case "1" -> login();
            case "2" -> signup();
            default  -> guestLogin();
        }
    }

    private void login() {
        System.out.print("  Email: ");
        String email = sc.nextLine().trim();
        System.out.print("  Password: ");
        String pass = sc.nextLine().trim();
        User user = userStore.get(email); // DSA: HashMap get O(1)
        if (user != null && user.getPassword().equals(pass)) {
            currentUser = user;
            System.out.println("\n  [OK] Welcome back, " + user.getName() + "!\n");
        } else {
            System.out.println("  [!] Invalid credentials. Logging in as Guest.\n");
            currentUser = new User("Guest");
        }
    }

    private void signup() {
        System.out.print("  Full Name: ");
        String name = sc.nextLine().trim();
        System.out.print("  Email: ");
        String email = sc.nextLine().trim();
        System.out.print("  Password (min 6 chars): ");
        String pass = sc.nextLine().trim();
        if (userStore.containsKey(email)) {
            System.out.println("  [!] Email already registered. Please sign in.\n");
            login(); return;
        }
        if (pass.length() < 6) {
            System.out.println("  [!] Password too short. Continuing as Guest.\n");
            currentUser = new User("Guest"); return;
        }
        User newUser = new User(name, email, pass);
        userStore.put(email, newUser); // DSA: HashMap put O(1)
        currentUser = newUser;
        System.out.println("\n  [OK] Account created! Welcome, " + name + "!\n");
    }

    private void guestLogin() {
        currentUser = new User("Guest");
        System.out.println("\n  Continuing as Guest.\n");
    }
}

// ============================================================
//  NAVIGATION MANAGER — LinkedList for screen history
// ============================================================
class NavigationManager {
    private Scanner sc;
    private MCQScreen      mcqScreen;
    private HRScreen       hrScreen;
    private CreativeScreen creativeScreen;
    private DashboardScreen dashboardScreen;

    // DSA: Doubly LinkedList for back navigation history
    private NavLinkedList navHistory = new NavLinkedList();

    public NavigationManager(Scanner sc) {
        this.sc = sc;
        mcqScreen       = new MCQScreen(sc);
        hrScreen        = new HRScreen(sc);
        creativeScreen  = new CreativeScreen(sc);
        dashboardScreen = new DashboardScreen(sc);
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> { navHistory.add("MCQ Test");      mcqScreen.show(); }
                case "2" -> { navHistory.add("HR Questions");  hrScreen.show(); }
                case "3" -> { navHistory.add("Creative Prep"); creativeScreen.show(); }
                case "4" -> { navHistory.add("Dashboard");     dashboardScreen.show(); }
                case "5" -> showDSAInfo();
                case "b", "B" -> {
                    if (navHistory.canGoBack()) {
                        String prev = navHistory.goBack(); // DSA: LinkedList traverse back
                        System.out.println("\n  [<] Went back to: " + prev + "\n");
                    } else {
                        Display.info("Already at home screen — nothing to go back to.");
                    }
                }
                case "0" -> { System.out.println("\n  Goodbye! Best of luck with your interviews!\n"); running = false; }
                default  -> Display.error("Invalid choice. Try again.");
            }
        }
    }

    private void printMenu() {
        String user = AuthManager.currentUser != null ? AuthManager.currentUser.getName() : "Guest";
        System.out.println("\n+================================================+");
        System.out.println("|         InterviewEdge  --  Main Menu           |");
        System.out.printf( "|  Logged in as: %-32s|%n", user);
        System.out.println("+================================================+");
        System.out.println("|  1.  MCQ Test                                  |");
        System.out.println("|  2.  HR Questions                              |");
        System.out.println("|  3.  Creative Prep                             |");
        System.out.println("|  4.  Dashboard                                 |");
        System.out.println("|  5.  DSA Concepts Info                         |");
        System.out.println("|  B.  Go Back  (Navigation History)             |");
        System.out.println("|  0.  Exit                                      |");
        System.out.println("+================================================+");
    }

    private void showDSAInfo() {
        Display.header("DSA CONCEPTS USED IN THIS PROJECT");
        String[][] dsaList = {
            {"ArrayList",    "Stores MCQ questions, HR questions, tips, scenarios"},
            {"LinkedList",   "Screen nav history — doubly linked for back nav"},
            {"Stack",        "Undo last MCQ answer (LIFO)"},
            {"Queue",        "MCQ question delivery in test session (FIFO)"},
            {"HashMap",      "User login/signup + HR category lookup  O(1)"},
            {"Merge Sort",   "Sort questions Easy->Medium->Hard  O(n log n)"},
            {"Bubble Sort",  "Alternative sort for small lists  O(n^2)"},
            {"Linear Search","Search HR questions by keyword  O(n)"},
            {"Binary Search","Find question by ID in sorted list  O(log n)"},
            {"Array",        "Skills data, techniques list"},
        };
        for (String[] d : dsaList)
            System.out.printf("  %-16s -> %s%n", d[0], d[1]);
        System.out.println("\n  [Press ENTER to go back]");
        sc.nextLine();
    }
}

// ============================================================
//  SCREEN: MCQ Test — uses Queue + Stack + Merge Sort
// ============================================================
class MCQScreen {
    private Scanner sc;
    private int score = 0;

    public MCQScreen(Scanner sc) { this.sc = sc; }

    public void show() {
        Display.header("MCQ TEST");
        System.out.println("  1. All Questions (Mixed)");
        System.out.println("  2. By Category");
        System.out.println("  3. Sorted by Difficulty (Easy -> Hard)  [Merge Sort]");
        System.out.println("  0. Back");
        System.out.print("\nChoose: ");
        String choice = sc.nextLine().trim();

        ArrayList<Question> selected = new ArrayList<>();
        switch (choice) {
            case "1" -> selected = new ArrayList<>(DataStore.questions);
            case "2" -> selected = pickCategory();
            case "3" -> {
                selected = Sorter.mergeSort(DataStore.questions);
                System.out.println("  [Sorted Easy -> Medium -> Hard using Merge Sort]\n");
            }
            case "0" -> { return; }
            default  -> selected = new ArrayList<>(DataStore.questions);
        }

        if (selected.isEmpty()) { Display.error("No questions found."); return; }
        runTest(selected);
    }

    private ArrayList<Question> pickCategory() {
        System.out.println("\n  1. Aptitude\n  2. Technical\n  3. Reasoning");
        System.out.print("Choose: ");
        String cat = sc.nextLine().trim();
        String catName = switch (cat) {
            case "1" -> "Aptitude";
            case "2" -> "Technical";
            case "3" -> "Reasoning";
            default  -> "Aptitude";
        };
        ArrayList<Question> filtered = new ArrayList<>();
        for (Question q : DataStore.questions)
            if (q.getCategory().equals(catName)) filtered.add(q);
        return filtered;
    }

    private void runTest(ArrayList<Question> list) {
        // DSA: Queue — load all questions, serve FIFO
        Queue<Question> qQueue = new Queue<>();
        for (Question q : list) qQueue.enqueue(q);

        // DSA: Stack — track answers for undo (LIFO)
        Stack<Integer> history = new Stack<>(list.size() + 10);

        score = 0;
        int total = list.size(), current = 1;
        System.out.println("\n  [Type A/B/C/D to answer | U = undo last | 0 = quit]\n");
        Display.divider();

        while (!qQueue.isEmpty()) {
            Question q = qQueue.dequeue(); // DSA: Queue dequeue

            System.out.printf("  Q%d/%d  [%s] [%s]%n", current, total, q.getCategory(), q.getDifficulty());
            System.out.println("  " + q.getText());
            System.out.println();
            for (String opt : q.getOptions()) System.out.println("    " + opt);
            System.out.println();
            System.out.print("  Answer: ");
            String input = sc.nextLine().trim().toUpperCase();

            if (input.equals("0")) break;

            if (input.equals("U")) {
                if (!history.isEmpty()) {
                    int undone = history.pop(); // DSA: Stack pop — undo
                    if (undone == 1) score--;
                    System.out.println("  [<] Answer undone.\n");
                } else {
                    System.out.println("  Nothing to undo.\n");
                }
                qQueue.enqueue(q); // re-add question
                continue;
            }

            int chosen = switch (input) {
                case "A" -> 0; case "B" -> 1; case "C" -> 2; case "D" -> 3; default -> -1;
            };

            if (chosen == -1) {
                System.out.println("  Invalid input. Skipping.\n");
                history.push(0); current++; continue;
            }

            if (chosen == q.getCorrectIndex()) {
                System.out.println("  [OK] Correct!\n");
                score++;
                history.push(1); // DSA: Stack push — mark correct
            } else {
                String cl = new String[]{"A","B","C","D"}[q.getCorrectIndex()];
                System.out.println("  [X] Wrong! Answer: " + cl + " -> " + q.getOptions()[q.getCorrectIndex()] + "\n");
                history.push(0); // DSA: Stack push — mark wrong
            }
            current++;
            Display.divider();
        }

        // Results
        Display.header("TEST RESULTS");
        double pct = total == 0 ? 0 : (score * 100.0 / total);
        System.out.printf("  Score     : %d / %d%n", score, total);
        System.out.printf("  Percentage: %.1f%%%n", pct);
        System.out.println();
        if      (pct >= 80) System.out.println("  [**] Excellent! You're interview-ready!");
        else if (pct >= 60) System.out.println("  [*]  Good job! Keep practicing.");
        else if (pct >= 40) System.out.println("  [~]  Needs improvement. Review the topics.");
        else                 System.out.println("  [!]  Keep going! Practice makes perfect.");
        System.out.println();
        if (AuthManager.currentUser != null) {
            AuthManager.currentUser.recordTest(score);
            System.out.println("  Result saved to your dashboard.");
        }
    }
}

// ============================================================
//  SCREEN: HR Questions — uses HashMap + Linear Search
// ============================================================
class HRScreen {
    private Scanner sc;
    public HRScreen(Scanner sc) { this.sc = sc; }

    public void show() {
        Display.header("HR QUESTIONS");
        boolean running = true;
        while (running) {
            // DSA: HashMap keySet — list all categories
            ArrayList<String> cats = new ArrayList<>(DataStore.hrData.keySet());
            System.out.println("  Categories:");
            for (int i = 0; i < cats.size(); i++)
                System.out.println("  " + (i+1) + ". " + cats.get(i));
            System.out.println("  " + (cats.size()+1) + ". Search Questions  [Linear Search]");
            System.out.println("  0. Back");
            System.out.print("\nChoose: ");
            String input = sc.nextLine().trim();

            if (input.equals("0"))                          { running = false; continue; }
            if (input.equals(String.valueOf(cats.size()+1))){ searchHR(); continue; }

            try {
                int idx = Integer.parseInt(input) - 1;
                if (idx >= 0 && idx < cats.size())
                    // DSA: HashMap get — O(1) lookup
                    showCategory(cats.get(idx), DataStore.hrData.get(cats.get(idx)));
            } catch (NumberFormatException ignored) {}
        }
    }

    private void showCategory(String category, ArrayList<HRQuestion> list) {
        Display.header("HR -- " + category.toUpperCase());
        // DSA: ArrayList iteration
        for (int i = 0; i < list.size(); i++) {
            HRQuestion q = list.get(i);
            System.out.println("  Q" + (i+1) + ". " + q.getQuestion());
            System.out.print("  [Press ENTER to see answer]");
            sc.nextLine();
            System.out.println("\n  ANSWER:\n  " + q.getAnswer());
            System.out.println();
            Display.tip(q.getTip());
            Display.divider();
        }
        System.out.println("  [Category done. Press ENTER to go back]");
        sc.nextLine();
    }

    private void searchHR() {
        System.out.print("\n  Keyword to search: ");
        String keyword = sc.nextLine().trim();
        ArrayList<HRQuestion> all = new ArrayList<>();
        for (ArrayList<HRQuestion> l : DataStore.hrData.values()) all.addAll(l);

        // DSA: Linear Search
        ArrayList<HRQuestion> results = Searcher.linearSearch(all, keyword);

        if (results.isEmpty()) { Display.error("No results for '" + keyword + "'."); return; }
        System.out.println("\n  Found " + results.size() + " result(s):\n");
        for (int i = 0; i < results.size(); i++)
            System.out.println("  " + (i+1) + ". [" + results.get(i).getCategory() + "] " + results.get(i).getQuestion());
        System.out.print("\n  Enter number to view (0 to skip): ");
        try {
            int n = Integer.parseInt(sc.nextLine().trim());
            if (n >= 1 && n <= results.size()) {
                HRQuestion q = results.get(n-1);
                System.out.println("\n  ANSWER:\n  " + q.getAnswer());
                System.out.println();
                Display.tip(q.getTip());
            }
        } catch (NumberFormatException ignored) {}
    }
}

// ============================================================
//  SCREEN: Creative Prep — HashMap + ArrayList
// ============================================================
class CreativeScreen {
    private Scanner sc;
    private Random rng = new Random();
    public CreativeScreen(Scanner sc) { this.sc = sc; }

    public void show() {
        Display.header("CREATIVE PREP");
        boolean running = true;
        while (running) {
            System.out.println("  1. STAR Method Guide");
            System.out.println("  2. Mock Interview Scenarios");
            System.out.println("  3. Elevator Pitch Builder");
            System.out.println("  4. Interview Techniques");
            System.out.println("  0. Back");
            System.out.print("\nChoose: ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1" -> showSTAR();
                case "2" -> showScenarios();
                case "3" -> showPitch();
                case "4" -> showTechniques();
                case "0" -> running = false;
            }
        }
    }

    private void showSTAR() {
        Display.header("STAR METHOD");
        System.out.println("  S - SITUATION : Set the context. Where, when, what was happening?");
        System.out.println("  T - TASK      : What was your responsibility or challenge?");
        System.out.println("  A - ACTION    : What specific steps did YOU take?");
        System.out.println("  R - RESULT    : What was the outcome? Use numbers if possible.");
        System.out.println();
        Display.tip("Practice STAR daily until it's second nature. Record yourself answering!");
        System.out.println("\n  [Press ENTER to go back]"); sc.nextLine();
    }

    private void showScenarios() {
        Display.header("MOCK INTERVIEW SCENARIOS");
        // DSA: HashMap keySet
        ArrayList<String> cats = new ArrayList<>(DataStore.scenarios.keySet());
        for (int i = 0; i < cats.size(); i++)
            System.out.println("  " + (i+1) + ". " + cats.get(i));
        System.out.println("  " + (cats.size()+1) + ". Random Scenario");
        System.out.println("  0. Back");
        System.out.print("\nChoose: ");
        String input = sc.nextLine().trim();
        if (input.equals("0")) return;

        String selected;
        if (input.equals(String.valueOf(cats.size()+1))) {
            selected = cats.get(rng.nextInt(cats.size()));
        } else {
            try {
                int idx = Integer.parseInt(input) - 1;
                selected = (idx >= 0 && idx < cats.size()) ? cats.get(idx) : cats.get(0);
            } catch (NumberFormatException e) { selected = cats.get(0); }
        }

        // DSA: HashMap get O(1)
        ArrayList<String> list = DataStore.scenarios.get(selected);
        String scenario = list.get(rng.nextInt(list.size())); // DSA: ArrayList random access
        System.out.println("\n  Category: " + selected);
        Display.divider();
        System.out.println("\n  " + scenario);
        System.out.println("\n  [Use STAR method. Press ENTER when done]"); sc.nextLine();
    }

    private void showPitch() {
        Display.header("ELEVATOR PITCH BUILDER");
        System.out.print("  Your current role/field: ");   String role  = sc.nextLine().trim();
        System.out.print("  Your top skill: ");            String skill = sc.nextLine().trim();
        System.out.print("  A key achievement: ");         String ach   = sc.nextLine().trim();
        System.out.print("  Why you want this role: ");    String why   = sc.nextLine().trim();
        System.out.println("\n  -- YOUR ELEVATOR PITCH --\n");
        System.out.println("  \"I'm a " + role + " with strong expertise in " + skill + ".");
        System.out.println("   " + ach + ".");
        System.out.println("   I'm excited about this role because " + why + ".");
        System.out.println("   I'd love to bring this experience to your team.\"\n");
        Display.tip("Practice until you can deliver it naturally in under 60 seconds!");
        System.out.println("\n  [Press ENTER to go back]"); sc.nextLine();
    }

    private void showTechniques() {
        Display.header("INTERVIEW TECHNIQUES");
        // DSA: Array iteration
        String[][] t = {
            {"Research",       "Look up the company's mission, news, competitors. Mention specifics."},
            {"Practice Aloud", "Don't just rehearse in your head — speaking reveals gaps."},
            {"Record Yourself","Watch for filler words, eye contact, and pacing."},
            {"Ask Questions",  "Prepare 5 thoughtful questions about culture, metrics, and growth."},
            {"Portfolio",      "Prepare a folder with projects, metrics, certificates, recommendations."},
            {"Follow Up",      "Send a thank-you email within 24 hours of every interview."},
        };
        for (String[] item : t) {
            System.out.printf("  %-18s -> %s%n", item[0], item[1]);
            System.out.println();
        }
        System.out.println("  [Press ENTER to go back]"); sc.nextLine();
    }
}

// ============================================================
//  SCREEN: Dashboard — ArrayList + Array
// ============================================================
class DashboardScreen {
    private Scanner sc;
    public DashboardScreen(Scanner sc) { this.sc = sc; }

    public void show() {
        Display.header("DASHBOARD");
        User user = AuthManager.currentUser;
        if (user == null) { Display.error("No user logged in."); return; }

        System.out.println("  User    : " + user.getName());
        System.out.println("  Account : " + (user.isGuest() ? "Guest (not saved)" : user.getEmail()));
        System.out.println();
        Display.divider();

        System.out.println("  YOUR STATS\n");
        System.out.printf("  %-22s %d%n",  "Tests Attempted:",  user.getTestsAttempted());
        System.out.printf("  %-22s %.1f%n","Average Score:",     user.getAvgScore());
        System.out.printf("  %-22s %d%n",  "Total Points:",     (int)(user.getTestsAttempted() * user.getAvgScore()));
        System.out.println();
        Display.divider();

        System.out.println("  SKILL READINESS\n");
        // DSA: Array
        String[][] skills = {{"Aptitude","72"},{"Technical","65"},{"HR Communication","80"},{"Reasoning","58"},{"Creative Prep","70"}};
        for (String[] s : skills) {
            int pct = Integer.parseInt(s[1]);
            String bar = "#".repeat(pct / 5) + ".".repeat(20 - pct / 5);
            System.out.printf("  %-18s [%s] %d%%%n", s[0], bar, pct);
        }
        System.out.println();
        Display.divider();

        System.out.println("  DAILY TIPS\n");
        // DSA: ArrayList iteration
        for (int i = 0; i < DataStore.tips.size(); i++)
            System.out.println("  " + (i+1) + ". " + DataStore.tips.get(i));
        System.out.println();

        System.out.println("  [Press ENTER to go back]");
        sc.nextLine();
    }
}
