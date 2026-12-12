package GUIs;

import Services.DocQueueFacade;
import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class MainFrame extends JFrame {
    // Screen names used with showScreen()
    public static final String START = "Start";
    public static final String CREATE_PROFILE = "CreateProfile";
    public static final String PROFILE = "Profile";
    public static final String HOME = "Home";
    public static final String APPOINTMENTS = "Appointments";
    public static final String PATIENT_BROWSER = "PatientBrowser";
    public static final String DOCTOR_BROWSER = "DoctorBrowser";
    public static final String MEDICAL_HISTORY = "MedicalHistory";

    private DocQueueFacade facade;
    private CardLayout cardLayout;
    private JPanel cardPanel;
    private HashMap<String, BasePanel> panels;

    public MainFrame(DocQueueFacade facade) {
        super("DocQueue");
        this.facade = facade; // must be set before the panels are created, they read it
        this.cardLayout = new CardLayout();
        this.cardPanel = new JPanel(cardLayout);
        this.panels = new HashMap<>();

        // Register screens here as the panels are implemented, e.g.:
        addScreen(START, new StartPanel(this)); 
        addScreen(CREATE_PROFILE, new CreateProfilePanel(this));
        addScreen(PROFILE, new ProfilePanel(this));
        addScreen(HOME, new HomePanel(this));
        addScreen(APPOINTMENTS, new AppointmentPanel(this));
        addScreen(PATIENT_BROWSER, new PatientBrowserPanel(this));
        addScreen(DOCTOR_BROWSER, new DoctorBrowserPanel(this));
        addScreen(MEDICAL_HISTORY, new MedicalHistoryPanel(this));

        add(cardPanel);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Safety net: save everything when the window is closed
        // (the facade already saves after every change)
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                facade.save();
            }
        });
        setSize(900, 600);
        setLocationRelativeTo(null);

        showScreen(START);
    }

    private void addScreen(String name, BasePanel panel) {
        panels.put(name, panel);
        cardPanel.add(panel, name);
    }

    public void showScreen(String name) {
        BasePanel panel = panels.get(name);
        if (panel == null) {
            return;
        }
        panel.refresh();
        cardLayout.show(cardPanel, name);
    }

    public BasePanel getPanel(String name) {
        return panels.get(name);
    }

    public DocQueueFacade getFacade() {
        return facade;
    }

    public void logout() {
        facade.logout();
        showScreen(START);
    }
}
