package wayfinder.data;

import wayfinder.model.*;
import wayfinder.util.PasswordUtil;

import java.util.*;
import java.util.stream.Collectors;



import wayfinder.model.*;
import wayfinder.util.PasswordUtil;

import java.util.*;
import java.util.stream.Collectors;
import java.io.*;
import java.nio.file.*;
import java.sql.*;

public class Database {

    private static final Path DATA_DIR = Paths.get(System.getProperty("user.home"), ".wayfinder");
    private static final Path DATA_FILE = DATA_DIR.resolve("wayfinder-data.ser");

    private static Database instance;

    private final Map<String, User> users = new LinkedHashMap<>();
    private final Map<String, MedicalCondition> conditions = new LinkedHashMap<>();
    private final Map<String, Experience> experiences = new LinkedHashMap<>();
    private final Map<String, Resource> resources = new LinkedHashMap<>();
    private final Map<String, Question> questions = new LinkedHashMap<>();

    private int userCounter = 100;
    private int conditionCounter = 100;
    private int experienceCounter = 100;
    private int resourceCounter = 100;
    private int questionCounter = 100;

    private Database() {
        if (isMysqlEnabled()) {
            if (loadFromMySql()) {
                return;
            }
            System.err.println("MySQL mode requested, but the app could not connect/load. Falling back to local file storage.");
        }
        if (!loadFromDisk()) {
            loadSampleData();
            saveToDisk();
        }
    }

    public static Database getInstance() {
        if (instance == null) instance = new Database();
        return instance;
    }


    private static class Snapshot implements Serializable {
        private static final long serialVersionUID = 1L;
        Map<String, User> users;
        Map<String, MedicalCondition> conditions;
        Map<String, Experience> experiences;
        Map<String, Resource> resources;
        Map<String, Question> questions;
        int userCounter, conditionCounter, experienceCounter, resourceCounter, questionCounter;
    }

    @SuppressWarnings("unchecked")
    private boolean loadFromDisk() {
        if (!Files.exists(DATA_FILE)) return false;
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(DATA_FILE))) {
            Snapshot snap = (Snapshot) in.readObject();
            users.clear(); users.putAll(snap.users);
            conditions.clear(); conditions.putAll(snap.conditions);
            experiences.clear(); experiences.putAll(snap.experiences);
            resources.clear(); resources.putAll(snap.resources);
            questions.clear(); questions.putAll(snap.questions);
            userCounter = snap.userCounter;
            conditionCounter = snap.conditionCounter;
            experienceCounter = snap.experienceCounter;
            resourceCounter = snap.resourceCounter;
            questionCounter = snap.questionCounter;
            return true;
        } catch (Exception ex) {
            System.err.println("Could not load saved WayFinder data, using sample data instead: " + ex.getMessage());
            users.clear(); conditions.clear(); experiences.clear(); resources.clear(); questions.clear();
            return false;
        }
    }

    public synchronized void saveToDisk() {
        if (isMysqlEnabled()) {
            saveToMySql();
        }
        try {
            Files.createDirectories(DATA_DIR);
            Snapshot snap = new Snapshot();
            snap.users = new LinkedHashMap<>(users);
            snap.conditions = new LinkedHashMap<>(conditions);
            snap.experiences = new LinkedHashMap<>(experiences);
            snap.resources = new LinkedHashMap<>(resources);
            snap.questions = new LinkedHashMap<>(questions);
            snap.userCounter = userCounter;
            snap.conditionCounter = conditionCounter;
            snap.experienceCounter = experienceCounter;
            snap.resourceCounter = resourceCounter;
            snap.questionCounter = questionCounter;
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(DATA_FILE))) {
                out.writeObject(snap);
            }
        } catch (IOException ex) {
            System.err.println("Could not save WayFinder data: " + ex.getMessage());
        }
    }

    public String getStorageLocation() { return DATA_FILE.toAbsolutePath().toString(); }

    private boolean isMysqlEnabled() {
        String mode = System.getProperty("wayfinder.db", System.getenv().getOrDefault("WAYFINDER_DB", "local"));
        return mode != null && mode.equalsIgnoreCase("mysql");
    }

    private String mysqlUrl() {
        return System.getProperty("wayfinder.mysql.url",
                System.getenv().getOrDefault("WAYFINDER_MYSQL_URL", "jdbc:mysql://localhost:3306/wayfinder?createDatabaseIfNotExist=true"));
    }

    private String mysqlUser() {
        return System.getProperty("wayfinder.mysql.user", System.getenv().getOrDefault("WAYFINDER_MYSQL_USER", "root"));
    }

    private String mysqlPassword() {
        return System.getProperty("wayfinder.mysql.password", System.getenv().getOrDefault("WAYFINDER_MYSQL_PASSWORD", ""));
    }

    private Connection mysqlConnection() throws SQLException {
        return DriverManager.getConnection(mysqlUrl(), mysqlUser(), mysqlPassword());
    }

    private boolean loadFromMySql() {
        try (Connection con = mysqlConnection()) {
            createMySqlSchema(con);
            users.clear(); conditions.clear(); experiences.clear(); resources.clear(); questions.clear();
            loadUsers(con); loadConditions(con); loadExperiences(con); loadResources(con); loadQuestions(con);
            if (users.isEmpty() || conditions.isEmpty()) {
                users.clear(); conditions.clear(); experiences.clear(); resources.clear(); questions.clear();
                loadSampleData();
                saveToMySql();
            }
            recalcCounters();
            return true;
        } catch (Exception ex) {
            System.err.println("MySQL load failed: " + ex.getMessage());
            users.clear(); conditions.clear(); experiences.clear(); resources.clear(); questions.clear();
            return false;
        }
    }

    private void createMySqlSchema(Connection con) throws SQLException {
        try (Statement st = con.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS users (user_id VARCHAR(32) PRIMARY KEY, username VARCHAR(80) UNIQUE, email VARCHAR(160), password_hash VARCHAR(255), name VARCHAR(160), location VARCHAR(80), is_admin BOOLEAN, is_active BOOLEAN)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS medical_conditions (condition_id VARCHAR(32) PRIMARY KEY, name VARCHAR(160), description TEXT, category VARCHAR(100), tags TEXT)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS experiences (experience_id VARCHAR(32) PRIMARY KEY, condition_id VARCHAR(32), author_id VARCHAR(32), author_name VARCHAR(160), title VARCHAR(255), content TEXT, region VARCHAR(80), rating INT, status VARCHAR(40), admin_note TEXT)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS resources (resource_id VARCHAR(32) PRIMARY KEY, condition_id VARCHAR(32), name VARCHAR(180), type VARCHAR(40), location VARCHAR(255), region VARCHAR(80), contact_info VARCHAR(120), feedback TEXT)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS questions (question_id VARCHAR(32) PRIMARY KEY, user_id VARCHAR(32), condition_id VARCHAR(32), question_text TEXT, answer TEXT, status VARCHAR(40), flagged BOOLEAN, flag_reason TEXT)");
        }
    }

    private void saveToMySql() {
        try (Connection con = mysqlConnection()) {
            createMySqlSchema(con);
            con.setAutoCommit(false);
            try (Statement st = con.createStatement()) {
                st.executeUpdate("DELETE FROM questions");
                st.executeUpdate("DELETE FROM resources");
                st.executeUpdate("DELETE FROM experiences");
                st.executeUpdate("DELETE FROM medical_conditions");
                st.executeUpdate("DELETE FROM users");
            }
            saveUsers(con); saveConditions(con); saveExperiences(con); saveResources(con); saveQuestions(con);
            con.commit();
        } catch (Exception ex) {
            System.err.println("MySQL save failed: " + ex.getMessage());
        }
    }

    private void saveUsers(Connection con) throws SQLException {
        String sql = "INSERT INTO users VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (User u : users.values()) {
                ps.setString(1, u.getUserId()); ps.setString(2, u.getUsername()); ps.setString(3, u.getEmail());
                ps.setString(4, u.getPasswordHash()); ps.setString(5, u.getName()); ps.setString(6, u.getLocation());
                ps.setBoolean(7, u.isAdmin()); ps.setBoolean(8, u.isActive()); ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void saveConditions(Connection con) throws SQLException {
        String sql = "INSERT INTO medical_conditions VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (MedicalCondition c : conditions.values()) {
                ps.setString(1, c.getConditionId()); ps.setString(2, c.getName()); ps.setString(3, c.getDescription());
                ps.setString(4, c.getCategory()); ps.setString(5, String.join(",", c.getTags())); ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void saveExperiences(Connection con) throws SQLException {
        String sql = "INSERT INTO experiences VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (Experience e : experiences.values()) {
                ps.setString(1, e.getExperienceId()); ps.setString(2, e.getConditionId()); ps.setString(3, e.getAuthorId());
                ps.setString(4, e.getAuthorName()); ps.setString(5, e.getTitle()); ps.setString(6, e.getContent());
                ps.setString(7, e.getRegion()); ps.setInt(8, e.getRating()); ps.setString(9, e.getStatus().name());
                ps.setString(10, e.getAdminNote()); ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void saveResources(Connection con) throws SQLException {
        String sql = "INSERT INTO resources VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (Resource r : resources.values()) {
                ps.setString(1, r.getResourceId()); ps.setString(2, r.getConditionId()); ps.setString(3, r.getName());
                ps.setString(4, r.getType().name()); ps.setString(5, r.getLocation()); ps.setString(6, r.getRegion());
                ps.setString(7, r.getContactInfo()); ps.setString(8, String.join("\n", r.getFeedbackList())); ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void saveQuestions(Connection con) throws SQLException {
        String sql = "INSERT INTO questions VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (Question q : questions.values()) {
                ps.setString(1, q.getQuestionId()); ps.setString(2, q.getUserId()); ps.setString(3, q.getConditionId());
                ps.setString(4, q.getQuestionText()); ps.setString(5, q.getAnswer()); ps.setString(6, q.getStatus().name());
                ps.setBoolean(7, q.isFlagged()); ps.setString(8, q.getFlagReason()); ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void loadUsers(Connection con) throws SQLException {
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM users")) {
            while (rs.next()) {
                User u = new User(rs.getString("user_id"), rs.getString("username"), rs.getString("email"), rs.getString("password_hash"), rs.getString("name"), rs.getString("location"), rs.getBoolean("is_admin"));
                u.setActive(rs.getBoolean("is_active"));
                users.put(u.getUserId(), u);
            }
        }
    }

    private void loadConditions(Connection con) throws SQLException {
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM medical_conditions")) {
            while (rs.next()) {
                MedicalCondition c = new MedicalCondition(rs.getString("condition_id"), rs.getString("name"), rs.getString("description"), rs.getString("category"));
                String tags = rs.getString("tags");
                if (tags != null && !tags.isBlank()) for (String t : tags.split(",")) c.addTag(t.trim());
                conditions.put(c.getConditionId(), c);
            }
        }
    }

    private void loadExperiences(Connection con) throws SQLException {
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM experiences")) {
            while (rs.next()) {
                Experience e = new Experience(rs.getString("experience_id"), rs.getString("condition_id"), rs.getString("author_id"), rs.getString("author_name"), rs.getString("title"), rs.getString("content"), rs.getString("region"), rs.getInt("rating"));
                e.setStatus(Experience.Status.valueOf(rs.getString("status")));
                e.setAdminNote(rs.getString("admin_note"));
                experiences.put(e.getExperienceId(), e);
            }
        }
    }

    private void loadResources(Connection con) throws SQLException {
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM resources")) {
            while (rs.next()) {
                Resource r = new Resource(rs.getString("resource_id"), rs.getString("condition_id"), rs.getString("name"), Resource.ResourceType.valueOf(rs.getString("type")), rs.getString("location"), rs.getString("region"), rs.getString("contact_info"));
                String fb = rs.getString("feedback");
                if (fb != null && !fb.isBlank()) for (String line : fb.split("\\n")) r.addFeedback(line);
                resources.put(r.getResourceId(), r);
            }
        }
    }

    private void loadQuestions(Connection con) throws SQLException {
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM questions")) {
            while (rs.next()) {
                Question q = new Question(rs.getString("question_id"), rs.getString("user_id"), rs.getString("condition_id"), rs.getString("question_text"));
                q.setAnswer(rs.getString("answer"));
                q.setStatus(Question.Status.valueOf(rs.getString("status")));
                q.setFlagged(rs.getBoolean("flagged"), rs.getString("flag_reason"));
                questions.put(q.getQuestionId(), q);
            }
        }
    }

    private void recalcCounters() {
        userCounter = maxNumeric(users.keySet(), "USR", userCounter);
        conditionCounter = maxNumeric(conditions.keySet(), "CON", conditionCounter);
        experienceCounter = maxNumeric(experiences.keySet(), "EXP", experienceCounter);
        resourceCounter = maxNumeric(resources.keySet(), "RES", resourceCounter);
        questionCounter = maxNumeric(questions.keySet(), "QST", questionCounter);
    }

    private int maxNumeric(Collection<String> ids, String prefix, int fallback) {
        int max = fallback;
        for (String id : ids) {
            if (id != null && id.startsWith(prefix)) {
                try { max = Math.max(max, Integer.parseInt(id.substring(prefix.length()))); }
                catch (NumberFormatException ignored) {}
            }
        }
        return max;
    }

    public String nextUserId()       { return "USR" + (++userCounter); }
    public String nextConditionId()  { return "CON" + (++conditionCounter); }
    public String nextExperienceId() { return "EXP" + (++experienceCounter); }
    public String nextResourceId()   { return "RES" + (++resourceCounter); }
    public String nextQuestionId()   { return "QST" + (++questionCounter); }

    private void loadSampleData() {
        // Admin
        User admin = new User("USR001", "admin", "admin@example.com",
                PasswordUtil.hash("admin123"), "Demo Admin", "Riyadh", true);
        users.put(admin.getUserId(), admin);

        // Sample users
        User demoUser = new User("USR002", "demo", "demo@example.com",
                PasswordUtil.hash("demo123"), "Demo User", "Riyadh", false);
        User parentUser = new User("USR003", "parent", "parent@example.com",
                PasswordUtil.hash("parent123"), "Parent User", "Jeddah", false);
        User communityUser = new User("USR004", "community", "community@example.com",
                PasswordUtil.hash("community123"), "Community User", "Dammam", false);
        users.put(demoUser.getUserId(), demoUser);
        users.put(parentUser.getUserId(), parentUser);
        users.put(communityUser.getUserId(), communityUser);

        // Conditions
        MedicalCondition autism = new MedicalCondition("CON001",
                "Autism Spectrum Disorder",
                "A developmental condition that affects communication, behavior, and social interaction. " +
                        "It is called a 'spectrum' because it encompasses a wide range of symptoms and severity levels. " +
                        "Early intervention and structured support significantly improve quality of life.",
                "Developmental");
        autism.addTag("ASD"); autism.addTag("autism"); autism.addTag("developmental");

        MedicalCondition bipolar = new MedicalCondition("CON002",
                "Bipolar Disorder",
                "A mental health condition characterized by extreme mood swings including emotional highs " +
                        "(mania or hypomania) and lows (depression). With proper treatment, individuals can lead " +
                        "fulfilling and productive lives.",
                "Mental Health");
        bipolar.addTag("bipolar"); bipolar.addTag("mood disorder"); bipolar.addTag("mania");

        MedicalCondition adhd = new MedicalCondition("CON003",
                "ADHD",
                "Attention Deficit Hyperactivity Disorder is a neurodevelopmental disorder affecting " +
                        "attention, impulse control, and activity levels. It commonly appears in childhood but " +
                        "can persist into adulthood.",
                "Developmental");
        adhd.addTag("ADHD"); adhd.addTag("attention"); adhd.addTag("hyperactivity");

        MedicalCondition diabetes = new MedicalCondition("CON004",
                "Type 1 Diabetes",
                "An autoimmune condition where the pancreas produces little or no insulin. " +
                        "People with Type 1 diabetes need daily insulin injections and careful blood sugar monitoring.",
                "Endocrine");
        diabetes.addTag("diabetes"); diabetes.addTag("insulin"); diabetes.addTag("blood sugar");

        MedicalCondition anxiety = new MedicalCondition("CON005",
                "Generalized Anxiety Disorder",
                "A common mental health condition characterized by persistent and excessive worry " +
                        "about various aspects of daily life. Symptoms include restlessness, fatigue, " +
                        "difficulty concentrating, and sleep problems.",
                "Mental Health");
        anxiety.addTag("anxiety"); anxiety.addTag("GAD"); anxiety.addTag("worry");

        conditions.put(autism.getConditionId(), autism);
        conditions.put(bipolar.getConditionId(), bipolar);
        conditions.put(adhd.getConditionId(), adhd);
        conditions.put(diabetes.getConditionId(), diabetes);
        conditions.put(anxiety.getConditionId(), anxiety);

        // Experiences
        addSampleExperiences(demoUser, parentUser, communityUser);

        // Resources
        addSampleResources();
    }

    private void addSampleExperiences(User demoUser, User parentUser, User communityUser) {
        // Published experiences
        Experience e1 = new Experience("EXP001", "CON001", demoUser.getUserId(), demoUser.getName(),
                "Finding the right school for my son",
                "After my son's diagnosis with ASD at age 3, we struggled for months trying to find " +
                        "the right educational environment. We tried two mainstream schools before discovering " +
                        "Al Noor Institute in Riyadh. The specialized staff there changed everything. " +
                        "My advice: don't settle — keep asking, keep researching, and trust your instincts as a parent. " +
                        "Applied Behavior Analysis (ABA) therapy combined with speech therapy made a remarkable difference " +
                        "within the first six months.",
                "Riyadh", 5);
        e1.setStatus(Experience.Status.PUBLISHED);

        Experience e2 = new Experience("EXP002", "CON001", communityUser.getUserId(), communityUser.getName(),
                "Early intervention made all the difference",
                "We were devastated when our daughter was diagnosed at 18 months. Starting therapy " +
                        "early — before age 2 — was the best decision we made. King Fahad Medical City has " +
                        "an excellent developmental pediatrics department. The wait was long (about 3 months) " +
                        "but worth it. We also joined a parent support group which helped us emotionally more than anything else.",
                "Riyadh", 5);
        e2.setStatus(Experience.Status.PUBLISHED);

        Experience e3 = new Experience("EXP003", "CON002", parentUser.getUserId(), parentUser.getName(),
                "Managing bipolar disorder at work",
                "I was diagnosed with bipolar disorder at 28. The hardest part was telling my employer. " +
                        "I eventually did, and it was liberating. Lithium has been effective for me — typically " +
                        "it takes a few weeks to stabilize. I work with a psychiatrist at King Abdulaziz Hospital " +
                        "in Jeddah and I cannot recommend it enough. Regular sleep, no alcohol, and meditation " +
                        "are my daily non-negotiables.",
                "Jeddah", 4);
        e3.setStatus(Experience.Status.PUBLISHED);

        Experience e4 = new Experience("EXP004", "CON003", demoUser.getUserId(), demoUser.getName(),
                "ADHD schools in Jeddah",
                "Al Noor Institute offers specialized ADHD programs with small class sizes. " +
                        "Wait time is around 2-4 weeks for assessment. The structured routine they provide " +
                        "has helped my nephew tremendously. Also look into neurofeedback therapy — " +
                        "it is non-medication and we saw improvements in focus within 2 months.",
                "Jeddah", 4);
        e4.setStatus(Experience.Status.PUBLISHED);

        Experience e5 = new Experience("EXP005", "CON002", communityUser.getUserId(), communityUser.getName(),
                "Best medication for bipolar",
                "After trying several medications, my psychiatrist recommended a combination approach. " +
                        "Lithium is typically the first-line treatment, but everyone responds differently. " +
                        "Be patient with the process — it took us 8 months to find the right balance. " +
                        "May constitute medical advice — please consult your doctor.",
                "Dammam", 3);
        e5.setStatus(Experience.Status.PUBLISHED);

        // Pending experience
        Experience e6 = new Experience("EXP006", "CON001", demoUser.getUserId(), demoUser.getName(),
                "ABA therapy centers comparison in Riyadh",
                "After visiting 5 different ABA therapy centers in Riyadh over the past year, " +
                        "I want to share a detailed comparison. King Fahad Medical City struggled to find " +
                        "ABA therapy during the first 3 months of our journey. The Madar Center for Autism " +
                        "at Al Malaz is highly recommended by families in our support group. " +
                        "They have certified behavior analysts and the monthly cost is reasonable compared to private centers.",
                "Riyadh", 5);

        experiences.put(e1.getExperienceId(), e1);
        experiences.put(e2.getExperienceId(), e2);
        experiences.put(e3.getExperienceId(), e3);
        experiences.put(e4.getExperienceId(), e4);
        experiences.put(e5.getExperienceId(), e5);
        experiences.put(e6.getExperienceId(), e6);
    }

    private void addSampleResources() {
        Resource r1 = new Resource("RES001", "CON001", "Al Noor Institute",
                Resource.ResourceType.SCHOOL, "Al Malaz District, Riyadh", "Riyadh",
                "+966 11 123 4567");

        Resource r2 = new Resource("RES002", "CON001", "King Fahad Medical City — Developmental Pediatrics",
                Resource.ResourceType.HOSPITAL, "Northern Ring Road, Riyadh", "Riyadh",
                "+966 11 288 9999");

        Resource r3 = new Resource("RES003", "CON001", "Madar Center for Autism",
                Resource.ResourceType.SUPPORT_CENTER, "Al Malaz, Riyadh", "Riyadh",
                "+966 11 456 7890");

        Resource r4 = new Resource("RES004", "CON002", "King Abdulaziz Hospital — Psychiatry",
                Resource.ResourceType.HOSPITAL, "Al Andalus District, Jeddah", "Jeddah",
                "+966 12 317 7777");

        Resource r5 = new Resource("RES005", "CON003", "Al Noor Institute — ADHD Program",
                Resource.ResourceType.SCHOOL, "Al Rawdah, Jeddah", "Jeddah",
                "+966 12 654 3210");

        Resource r6 = new Resource("RES006", "CON004", "Saudi Diabetes Society",
                Resource.ResourceType.SUPPORT_CENTER, "King Fahad Road, Riyadh", "Riyadh",
                "+966 11 999 8877");

        Resource r7 = new Resource("RES007", "CON005", "Mind Wellness Clinic",
                Resource.ResourceType.THERAPIST, "Olaya District, Riyadh", "Riyadh",
                "+966 11 333 2211");

        resources.put(r1.getResourceId(), r1);
        resources.put(r2.getResourceId(), r2);
        resources.put(r3.getResourceId(), r3);
        resources.put(r4.getResourceId(), r4);
        resources.put(r5.getResourceId(), r5);
        resources.put(r6.getResourceId(), r6);
        resources.put(r7.getResourceId(), r7);
    }

    public User getUserById(String id) { return users.get(id); }

    public List<User> getAllUsers() { return new ArrayList<>(users.values()); }

    public User getUserByUsername(String username) {
        return users.values().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst().orElse(null);
    }

    public boolean usernameExists(String username) {
        return users.values().stream().anyMatch(u -> u.getUsername().equalsIgnoreCase(username));
    }

    public boolean emailExists(String email) {
        return users.values().stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
    }

    public void saveUser(User user) { users.put(user.getUserId(), user); saveToDisk(); }

    public void deleteUser(String userId) { users.remove(userId); experiences.values().removeIf(e -> e.getAuthorId().equals(userId)); saveToDisk(); }

    public MedicalCondition getConditionById(String id) { return conditions.get(id); }

    public List<MedicalCondition> searchConditions(String keyword) {
        return conditions.values().stream()
                .filter(c -> c.matchesKeyword(keyword))
                .collect(Collectors.toList());
    }

    public List<MedicalCondition> getAllConditions() { return new ArrayList<>(conditions.values()); }

    public void saveCondition(MedicalCondition condition) {
        conditions.put(condition.getConditionId(), condition);
        saveToDisk();
    }

    public Experience getExperienceById(String id) { return experiences.get(id); }

    public List<Experience> getExperiencesByCondition(String conditionId, Experience.Status status) {
        return experiences.values().stream()
                .filter(e -> e.getConditionId().equals(conditionId))
                .filter(e -> status == null || e.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Experience> getExperiencesByConditionAndRegion(String conditionId, String region) {
        return experiences.values().stream()
                .filter(e -> e.getConditionId().equals(conditionId))
                .filter(e -> e.getStatus() == Experience.Status.PUBLISHED)
                .filter(e -> region == null || region.isBlank() || region.equals("All")
                        || e.getRegion().equalsIgnoreCase(region))
                .collect(Collectors.toList());
    }

    public List<Experience> getExperiencesByUser(String userId) {
        return experiences.values().stream()
                .filter(e -> e.getAuthorId().equals(userId))
                .collect(Collectors.toList());
    }

    public List<Experience> getPendingExperiences() {
        return experiences.values().stream()
                .filter(e -> e.getStatus() == Experience.Status.PENDING)
                .collect(Collectors.toList());
    }

    public List<Experience> getAllPublishedExperiences() {
        return experiences.values().stream()
                .filter(e -> e.getStatus() == Experience.Status.PUBLISHED)
                .collect(Collectors.toList());
    }

    public void saveExperience(Experience experience) {
        experiences.put(experience.getExperienceId(), experience);
        saveToDisk();
    }

    public void deleteExperience(String experienceId) { experiences.remove(experienceId); saveToDisk(); }

    // ─── Resource operations ─────────────────────────────────────────────────────
    public List<Resource> getResourcesByCondition(String conditionId, String region) {
        return resources.values().stream()
                .filter(r -> r.getConditionId().equals(conditionId))
                .filter(r -> region == null || region.isBlank() || region.equals("All")
                        || r.getRegion().equalsIgnoreCase(region))
                .collect(Collectors.toList());
    }

    public Resource getResourceById(String id) { return resources.get(id); }

    public void saveResource(Resource resource) { resources.put(resource.getResourceId(), resource); saveToDisk(); }

    public Question getQuestionById(String id) { return questions.get(id); }

    public List<Question> getFlaggedQuestions() {
        return questions.values().stream()
                .filter(Question::isFlagged)
                .collect(Collectors.toList());
    }

    public List<Question> getAllQuestions() { return new ArrayList<>(questions.values()); }

    public void saveQuestion(Question question) { questions.put(question.getQuestionId(), question); saveToDisk(); }

    public int countPublishedExperiences() {
        return (int) experiences.values().stream()
                .filter(e -> e.getStatus() == Experience.Status.PUBLISHED).count();
    }

    public int countPendingExperiences() {
        return (int) experiences.values().stream()
                .filter(e -> e.getStatus() == Experience.Status.PENDING).count();
    }

    public int countFlaggedQuestions() {
        return (int) questions.values().stream().filter(Question::isFlagged).count();
    }
}
