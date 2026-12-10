@startuml DocQueue_Class_Diagram

skinparam style strictuml
skinparam monochrome true
skinparam shadowing false
skinparam classAttributeIconSize 0
skinparam packageStyle folder
hide circle
hide empty members

title DocQueue - Class Diagram

' ===================== Library types =====================
interface "java.io::Serializable" as Serializable <<interface>>

interface "java.awt.event::ActionListener" as ActionListener <<interface>> {
  + actionPerformed(e: ActionEvent): void
}

class "javax.swing::JFrame" as JFrame
class "javax.swing::JPanel" as JPanel
class "javax.swing::JDialog" as JDialog
abstract class "javax.swing.table::AbstractTableModel" as AbstractTableModel

' ===================== Default package =====================
class Main {
  {static} + main(args: String[]): void
}

' ===================== Models =====================
package Models {

  abstract class Person {
    - name: String
    - dateOfBirth: LocalDate
    - phoneNumber: String
    - email: String
    + updateProfile(name: String, dateOfBirth: LocalDate, phoneNumber: String, email: String): void
    {abstract} + getRole(): String
    + toString(): String
  }

  class Patient {
    - registeredDoctors: ArrayList<Doctor>
    - appointments: ArrayList<Appointment>
    - medicalHistory: ArrayList<MedicalRecord>
    + getRole(): String
    + registerWithDoctor(doctor: Doctor): void
    + isRegisteredWith(doctor: Doctor): boolean
    + bookAppointment(doctor: Doctor, dateTime: LocalDateTime): Appointment
    + cancelAppointment(appointment: Appointment): void
    + rescheduleAppointment(appointment: Appointment, newDateTime: LocalDateTime): Appointment
    + rateDoctor(doctor: Doctor, stars: int, note: String): Rating
    + addMedicalRecord(record: MedicalRecord): void
  }

  class Doctor {
    - patients: ArrayList<Patient>
    - appointments: ArrayList<Appointment>
    - ratings: ArrayList<Rating>
    + getRole(): String
    + addPatient(patient: Patient): void
    + searchPatients(name: String): ArrayList<Patient>
    + isAvailable(dateTime: LocalDateTime): boolean
    + getAvailableTimes(date: LocalDate): ArrayList<LocalDateTime>
    + addAppointment(appointment: Appointment): void
    + removeAppointment(appointment: Appointment): void
    + createMedicalRecord(patient: Patient, diagnosis: String, notes: String): MedicalRecord
    + editMedicalRecord(record: MedicalRecord, diagnosis: String, notes: String): boolean
    + addRating(rating: Rating): void
    + getAverageRating(): double
  }

  class Appointment {
    {static} + BOOKED: String = "Booked" {readOnly}
    {static} + CANCELLED: String = "Cancelled" {readOnly}
    - patient: Patient
    - doctor: Doctor
    - dateTime: LocalDateTime
    - status: String
    + cancel(): void
    + isCancelled(): boolean
    + toString(): String
  }

  class MedicalRecord {
    - date: LocalDate
    - diagnosis: String
    - notes: String
    - doctor: Doctor
    - patient: Patient
    + isCreatedBy(doctor: Doctor): boolean
  }

  class Rating {
    - stars: int
    - note: String
    - patient: Patient
    - doctor: Doctor
    + toString(): String
  }

  class AppointmentSystem {
    - doctors: ArrayList<Doctor>
    - patients: ArrayList<Patient>
    - currentUser: Person
    + addDoctor(doctor: Doctor): void
    + addPatient(patient: Patient): void
    + addPerson(person: Person): void
    + searchDoctorsByRating(minRating: double): ArrayList<Doctor>
  }

  class PersonFactory {
    {static} + PATIENT: String = "Patient" {readOnly}
    {static} + DOCTOR: String = "Doctor" {readOnly}
    {static} + getRoles(): String[]
    {static} + createPerson(role: String, name: String, dateOfBirth: LocalDate, phoneNumber: String, email: String): Person
  }

  class ProfileValidator {
    {static} + validate(name: String, dobText: String, phoneNumber: String, email: String): String
    {static} - isBlank(text: String): boolean
  }

  class WorkingHours {
    {static} + OPEN_HOUR: int = 9 {readOnly}
    {static} + LAST_START_HOUR: int = 16 {readOnly}
    {static} + isWorkingDay(date: LocalDate): boolean
    {static} + isWorkingSlot(dateTime: LocalDateTime): boolean
  }

  note bottom of Rating
    {stars >= 1 and stars <= 5}
    note is optional
  end note
}

' ===================== Services =====================
package Services {
  class DocQueueFacade {
    - system: AppointmentSystem {readOnly}
    + login(user: Person): void
    + logout(): void
    + getCurrentUser(): Person
    + getCurrentPatient(): Patient
    + getCurrentDoctor(): Doctor
    + getAllUsers(): ArrayList<Person>
    + createProfile(role: String, name: String, dobText: String, phoneNumber: String, email: String): String
    + updateProfile(person: Person, name: String, dobText: String, phoneNumber: String, email: String): String
    + getDoctors(): ArrayList<Doctor>
    + searchDoctorsByRating(minRating: double): ArrayList<Doctor>
    + registerWithDoctor(patient: Patient, doctor: Doctor): void
    + rateDoctor(patient: Patient, doctor: Doctor, stars: int, note: String): Rating
    + searchPatients(doctor: Doctor, name: String): ArrayList<Patient>
    + getAvailableTimes(doctor: Doctor, date: LocalDate): ArrayList<LocalDateTime>
    + bookAppointment(patient: Patient, doctor: Doctor, dateTime: LocalDateTime): Appointment
    + rescheduleAppointment(patient: Patient, appointment: Appointment, newDateTime: LocalDateTime): Appointment
    + cancelAppointment(patient: Patient, appointment: Appointment): void
    + createMedicalRecord(doctor: Doctor, patient: Patient, diagnosis: String, notes: String): MedicalRecord
    + editMedicalRecord(doctor: Doctor, record: MedicalRecord, diagnosis: String, notes: String): boolean
    + save(): void
  }
}

' ===================== Data =====================
package Data {
  class DataStore {
    {static} - DATA_FILE: Path {readOnly}
    {static} - TEMP_FILE: Path {readOnly}
    {static} + load(): AppointmentSystem
    {static} + save(system: AppointmentSystem): void
  }
}

' ===================== GUIs =====================
package GUIs {

  class MainFrame {
    {static} + START: String = "Start" {readOnly}
    {static} + CREATE_PROFILE: String = "CreateProfile" {readOnly}
    {static} + PROFILE: String = "Profile" {readOnly}
    {static} + HOME: String = "Home" {readOnly}
    {static} + APPOINTMENTS: String = "Appointments" {readOnly}
    {static} + PATIENT_BROWSER: String = "PatientBrowser" {readOnly}
    {static} + DOCTOR_BROWSER: String = "DoctorBrowser" {readOnly}
    {static} + MEDICAL_HISTORY: String = "MedicalHistory" {readOnly}
    - facade: DocQueueFacade
    - cardLayout: CardLayout
    - cardPanel: JPanel
    - panels: HashMap<String, BasePanel>
    - addScreen(name: String, panel: BasePanel): void
    + showScreen(name: String): void
    + getPanel(name: String): BasePanel
    + logout(): void
  }

  abstract class BasePanel {
    # frame: MainFrame
    # facade: DocQueueFacade
    {abstract} + refresh(): void
    {abstract} + actionPerformed(e: ActionEvent): void
  }

  class StartPanel {
    - userList: JList<Person>
    - loginButton: JButton
    - createProfileButton: JButton
    + refresh(): void
    + actionPerformed(e: ActionEvent): void
  }

  class CreateProfilePanel {
    - roleBox: JComboBox<String>
    - nameField: JTextField
    - dobField: JTextField
    - phoneField: JTextField
    - emailField: JTextField
    - createButton: JButton
    - backButton: JButton
    + refresh(): void
    + actionPerformed(e: ActionEvent): void
    - showError(message: String): void
  }

  class ProfilePanel {
    - nameField: JTextField
    - dobField: JTextField
    - phoneField: JTextField
    - emailField: JTextField
    - editButton: JButton
    - saveButton: JButton
    - backButton: JButton
    + refresh(): void
    + actionPerformed(e: ActionEvent): void
    - setFieldsEditable(editable: boolean): void
  }

  class HomePanel {
    - welcomeLabel: JLabel
    - buttonPanel: JPanel
    - logoutButton: JButton
    + refresh(): void
    + actionPerformed(e: ActionEvent): void
    - addMenuButton(text: String, screen: String): void
  }

  class AppointmentPanel {
    {static} - TIME_FORMAT: DateTimeFormatter {readOnly}
    - doctorBox: JComboBox<Doctor>
    - dateField: JTextField
    - timeBox: JComboBox<LocalDateTime>
    - appointmentList: JList<Appointment>
    - bookButton: JButton
    - cancelButton: JButton
    - rescheduleButton: JButton
    - backButton: JButton
    - loading: boolean = false
    + refresh(): void
    + actionPerformed(e: ActionEvent): void
    - loadAvailableTimes(): void
    - bookAppointment(): void
    - rescheduleAppointment(): void
    - cancelAppointment(): void
  }

  class PatientBrowserPanel {
    - patientTable: JTable
    - tableModel: TableModelAdapter<Patient>
    - searchField: JTextField
    - searchButton: JButton
    - showAllButton: JButton
    - viewHistoryButton: JButton
    - backButton: JButton
    + refresh(): void
    + actionPerformed(e: ActionEvent): void
    - loadPatients(patients: ArrayList<Patient>): void
  }

  class DoctorBrowserPanel {
    - doctorTable: JTable
    - tableModel: TableModelAdapter<Doctor>
    - minRatingField: JTextField
    - searchButton: JButton
    - showAllButton: JButton
    - registerButton: JButton
    - viewRatingsButton: JButton
    - rateButton: JButton
    - backButton: JButton
    + refresh(): void
    + actionPerformed(e: ActionEvent): void
    - searchByRating(): void
    - registerWithSelectedDoctor(): void
    - loadDoctors(doctors: ArrayList<Doctor>): void
    - getSelectedDoctor(): Doctor
    - formatRating(doctor: Doctor): String
    - isRegistered(doctor: Doctor): boolean
  }

  class MedicalHistoryPanel {
    - patient: Patient
    - recordTable: JTable
    - tableModel: TableModelAdapter<MedicalRecord>
    - addRecordButton: JButton
    - editRecordButton: JButton
    - backButton: JButton
    - titleLabel: JLabel
    + refresh(): void
    + actionPerformed(e: ActionEvent): void
  }

  class TableModelAdapter<T> {
    - columns: String[] {readOnly}
    - rowMapper: Function<T, Object[]> {readOnly}
    - items: List<T>
    + getItemAt(row: int): T
    + refreshRow(row: int): void
    + refreshAll(): void
    + getRowCount(): int
    + getColumnCount(): int
    + getColumnName(column: int): String
    + getValueAt(row: int, column: int): Object
  }

  abstract class BaseDialog {
    # frame: MainFrame
    {abstract} + actionPerformed(e: ActionEvent): void
  }

  abstract class FormDialogTemplate {
    - form: JPanel
    - constraints: GridBagConstraints
    - submitButton: JButton
    - cancelButton: JButton
    # buildDialog(submitText: String): void
    # addRow(label: String, field: JComponent): void
    + actionPerformed(e: ActionEvent): void
    # showError(message: String): void
    {abstract} # addFields(): void
    {abstract} # submit(): boolean
  }

  class MedicalRecordDialog {
    - patient: Patient
    - record: MedicalRecord
    - diagnosisField: JTextField
    - notesArea: JTextArea
    # addFields(): void
    # submit(): boolean
  }

  class AddRatingDialog {
    - doctor: Doctor
    - patient: Patient
    - starsBox: JComboBox<Integer>
    - noteArea: JTextArea
    # addFields(): void
    # submit(): boolean
  }

  class ViewRatingsDialog {
    - doctor: Doctor
    - ratingList: JList<Rating>
    - averageLabel: JLabel
    - closeButton: JButton
    + actionPerformed(e: ActionEvent): void
  }
}

' ===================== Generalization / Realization =====================
Person <|-- Patient
Person <|-- Doctor

Person ..|> Serializable
Appointment ..|> Serializable
MedicalRecord ..|> Serializable
Rating ..|> Serializable
AppointmentSystem ..|> Serializable

JFrame <|-- MainFrame
JPanel <|-- BasePanel
BasePanel ..|> ActionListener
JDialog <|-- BaseDialog
BaseDialog ..|> ActionListener
AbstractTableModel <|-- TableModelAdapter

BasePanel <|-- StartPanel
BasePanel <|-- CreateProfilePanel
BasePanel <|-- ProfilePanel
BasePanel <|-- HomePanel
BasePanel <|-- AppointmentPanel
BasePanel <|-- PatientBrowserPanel
BasePanel <|-- DoctorBrowserPanel
BasePanel <|-- MedicalHistoryPanel

BaseDialog <|-- FormDialogTemplate
BaseDialog <|-- ViewRatingsDialog
FormDialogTemplate <|-- MedicalRecordDialog
FormDialogTemplate <|-- AddRatingDialog

' ===================== Model associations =====================
AppointmentSystem "1" o--> "doctors 0..*" Doctor
AppointmentSystem "1" o--> "patients 0..*" Patient
AppointmentSystem --> "currentUser 0..1" Person

Patient "patients 0..*" -- "registeredDoctors 0..*" Doctor
Patient "patient 1" -- "appointments 0..*" Appointment
Doctor "doctor 1" -- "appointments 0..*" Appointment
Patient "patient 1" *-- "medicalHistory 0..*" MedicalRecord
MedicalRecord "0..*" --> "doctor 1" Doctor
Doctor "doctor 1" *-- "ratings 0..*" Rating
Rating "0..*" --> "patient 1" Patient

' ===================== Service / Data associations =====================
DocQueueFacade --> "system 1" AppointmentSystem

' ===================== GUI associations =====================
MainFrame "frame 1" *-- "panels 1..*" BasePanel
MainFrame --> "facade 1" DocQueueFacade
BasePanel --> "facade 1" DocQueueFacade
BaseDialog --> "frame 1" MainFrame
PatientBrowserPanel *--> "tableModel 1" TableModelAdapter
DoctorBrowserPanel *--> "tableModel 1" TableModelAdapter
MedicalHistoryPanel *--> "tableModel 1" TableModelAdapter

' ===================== Dependencies =====================
Main ..> DataStore : «use»
Main ..> DocQueueFacade : «create»
Main ..> MainFrame : «create»

DocQueueFacade ..> DataStore : «use»
DocQueueFacade ..> PersonFactory : «use»
DocQueueFacade ..> ProfileValidator : «use»
DataStore ..> AppointmentSystem : «use»

PersonFactory ..> Doctor : «create»
PersonFactory ..> Patient : «create»
Doctor ..> WorkingHours : «use»

CreateProfilePanel ..> PersonFactory : «use»
AppointmentPanel ..> WorkingHours : «use»
PatientBrowserPanel ..> MedicalHistoryPanel : «use»
DoctorBrowserPanel ..> ViewRatingsDialog : «create»
DoctorBrowserPanel ..> AddRatingDialog : «create»
MedicalHistoryPanel ..> MedicalRecordDialog : «create»

@enduml
