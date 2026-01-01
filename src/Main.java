import javax.swing.*;
import java.awt.*;
import java.io.File;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import java.awt.image.BufferedImage;
import java.awt.event.KeyEvent;




public class Main {
    private static JPanel centerPanel;
    private static JLabel lblMessage;

    // State of the PDF page
    private static PDDocument currentDocument;
    private static PDFRenderer currentRenderer;
    private static int currentPage = 0;
    private static int totalPages = 0;

    // For scaling
    private static float zoomScale = 1.0f;

    // Nav buttons
    private static JButton btnPrevious;
    private static JButton btnNext;

    // Lists for navigation
    private static DefaultListModel<String> departmentModel;
    private static JList<String> lstDepartments;

    // PDF file list
    private static DefaultListModel<String> pdfListModel;
    private static JList<String> lstPDFs;
    private static File[] currentPDFFiles;

    // Full-screen mode tracking
    private static boolean isFullScreen = false;
    private static JPanel leftContainer; 

    private static JButton btnFullScreen;
    private static JButton btnExitFullScreen;

    public static void main(String[] args) {
        // Create main frame
        JFrame frame = new JFrame("Mzuzu University - Past Papers Viewer");
        // Set size
        frame.setSize(1200, 700);
        //for closing operation
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Center the frame
        frame.setLocationRelativeTo(null);

        // Keyboard shortcut for full-screen
        frame.getRootPane().registerKeyboardAction(
            e -> {
                if (isFullScreen) {
                    exitFullScreen();
                } else {
                    enterFullScreen();
                }
            },
            KeyStroke.getKeyStroke(KeyEvent.VK_F11, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        // ESC to exit full-screen
        frame.getRootPane().registerKeyboardAction(
            e -> {
                if (isFullScreen) {
                    exitFullScreen();
                }
            },
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        // Create buttons
        JButton btnBrowse = new JButton("Browse PDF");
        lblMessage = new JLabel("No file selected");
        btnPrevious = new JButton("◄ Previous");
        btnNext = new JButton("Next ►");

        // Zoom controls
        JButton btnZoomIn = new JButton("🔍+");
        JButton btnZoomOut = new JButton("🔍-");
        JButton btnZoomFit = new JButton("Fit Width");

        // Full-screen buttons 
        btnFullScreen = new JButton("⛶ Full Screen");
        btnExitFullScreen = new JButton("⛶ Exit Full Screen");
        btnExitFullScreen.setVisible(false);  // Initially hidden the exit button

        // Go to page
        JTextField txtPageNumber = new JTextField(5);
        JButton btnGoPage = new JButton("Go");

        // Faculty dropdown
        String[] faculties = {
            "Select Faculty...",
            "Education",
            "Environmental Sciences",
            "Health Sciences",
            "Humanities and Social Sciences",
            "Science, Technology and Innovation",
            "Tourism, Hospitality and Management"
        };

        JComboBox<String> cmbFaculty = new JComboBox<>(faculties);
        cmbFaculty.setPreferredSize(new Dimension(250, 30));

        // DEPARTMENT list
        departmentModel = new DefaultListModel<>();
        // Initially empty
        lstDepartments = new JList<>(departmentModel);
        //set selection mode
        lstDepartments.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        //set font and border
        lstDepartments.setFont(new Font("Arial", Font.PLAIN, 12));
        //set padding for list
        lstDepartments.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JScrollPane departmentScroll = new JScrollPane(lstDepartments);
        departmentScroll.setPreferredSize(new Dimension(200, 0));

        // PDF FILE list
        pdfListModel = new DefaultListModel<>();
        // Initially empty
        lstPDFs = new JList<>(pdfListModel);
        // Single selection
        lstPDFs.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lstPDFs.setFont(new Font("Arial", Font.PLAIN, 11));
        lstPDFs.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JScrollPane pdfScrollPane = new JScrollPane(lstPDFs);  // FIX: Added lstPDFs
        pdfScrollPane.setPreferredSize(new Dimension(280, 0));

        // Button styling
        Font buttonFont = new Font("Arial", Font.BOLD, 12);
        Color navColor = new Color(70, 130, 180);
        Color browseColor = new Color(34, 139, 34);

        // Browse button
        btnBrowse.setPreferredSize(new Dimension(120, 35));
        btnBrowse.setBackground(browseColor);
        btnBrowse.setForeground(Color.WHITE);
        btnBrowse.setFont(buttonFont);
        //set focus painted to false
        btnBrowse.setFocusPainted(false);

        // Navigation buttons
        btnPrevious.setPreferredSize(new Dimension(110, 35));
        btnPrevious.setBackground(navColor);
        btnPrevious.setForeground(Color.WHITE);
        btnPrevious.setFont(buttonFont);
        btnPrevious.setFocusPainted(false);
        btnPrevious.setEnabled(false);

        btnNext.setPreferredSize(new Dimension(110, 35));
        btnNext.setBackground(navColor);
        btnNext.setForeground(Color.WHITE);
        btnNext.setFont(buttonFont);
        btnNext.setFocusPainted(false);
        btnNext.setEnabled(false);

        // Zoom buttons
        btnZoomIn.setPreferredSize(new Dimension(60, 35));
        btnZoomIn.setFont(buttonFont);
        btnZoomOut.setPreferredSize(new Dimension(60, 35));
        btnZoomOut.setFont(buttonFont);
        btnZoomFit.setPreferredSize(new Dimension(100, 35));
        btnZoomFit.setFont(buttonFont);

        // Go to page button
        btnGoPage.setPreferredSize(new Dimension(60, 35));
        btnGoPage.setFont(buttonFont);

        // Full-screen buttons (ADD THIS)
        btnFullScreen.setPreferredSize(new Dimension(120, 35));
        btnFullScreen.setFont(buttonFont);
        btnFullScreen.setBackground(new Color(128, 0, 128));  // Purple
        btnFullScreen.setForeground(Color.WHITE);
        btnFullScreen.setFocusPainted(false);
        btnExitFullScreen.setPreferredSize(new Dimension(140, 35));
        btnExitFullScreen.setFont(buttonFont);
        btnExitFullScreen.setBackground(new Color(220, 20, 60));  // Crimson red
        btnExitFullScreen.setForeground(Color.WHITE);
        btnExitFullScreen.setFocusPainted(false);
        // LEFT panel - faculty and departments
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setPreferredSize(new Dimension(260, 0));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(220, 220, 220)));

        JPanel facultyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        facultyPanel.setBackground(Color.WHITE);
        facultyPanel.add(new JLabel("Faculty:"));
        facultyPanel.add(cmbFaculty);

        leftPanel.add(facultyPanel, BorderLayout.NORTH);
        leftPanel.add(departmentScroll, BorderLayout.CENTER);

        // MIDDLE panel - PDF file list
        JPanel middlePanel = new JPanel(new BorderLayout());
        middlePanel.setPreferredSize(new Dimension(290, 0));
        middlePanel.setBackground(Color.WHITE);  
        middlePanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(220, 220, 220)));

        JLabel lblPDFHeader = new JLabel("  Past Papers & Books");
        lblPDFHeader.setFont(new Font("Arial", Font.BOLD, 13));
        lblPDFHeader.setBorder(BorderFactory.createEmptyBorder(8, 5, 8, 5));
        lblPDFHeader.setBackground(new Color(240, 240, 240));
        lblPDFHeader.setOpaque(true);

        middlePanel.add(lblPDFHeader, BorderLayout.NORTH);
        middlePanel.add(pdfScrollPane, BorderLayout.CENTER);  // FIX: Changed to CENTER

        // TOP panel - controls
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topPanel.setBackground(new Color(245, 245, 245));
        topPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(200, 200, 200)));




        // Add components to top panel
        topPanel.add(btnBrowse);
        topPanel.add(new JSeparator(SwingConstants.VERTICAL));
        topPanel.add(btnPrevious);
        topPanel.add(btnNext);
        topPanel.add(new JLabel("  Page:"));
        topPanel.add(txtPageNumber);
        topPanel.add(btnGoPage);
        topPanel.add(new JSeparator(SwingConstants.VERTICAL));
        topPanel.add(new JLabel("  Zoom:"));
        topPanel.add(btnZoomOut);
        topPanel.add(btnZoomIn);
        topPanel.add(btnZoomFit);


        topPanel.add(new JSeparator(SwingConstants.VERTICAL));
        topPanel.add(btnFullScreen);
        topPanel.add(btnExitFullScreen);



        // CENTER panel - PDF viewer
        centerPanel = new JPanel(new GridBagLayout()); // Center content
        centerPanel.setBackground(Color.LIGHT_GRAY);

        JLabel lblPlaceholder = new JLabel("Select a PDF file to view");
        lblPlaceholder.setFont(new Font("Arial", Font.PLAIN, 18));
        lblPlaceholder.setForeground(Color.GRAY);
        centerPanel.add(lblPlaceholder);

        //scroll pane for center panel
        JScrollPane centerScrollPane = new JScrollPane(centerPanel);
        centerScrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // BOTTOM panel - status
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        bottomPanel.setBackground(new Color(245, 245, 245));
        bottomPanel.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(200, 200, 200)));
        lblMessage.setFont(new Font("Arial", Font.PLAIN, 12));
        bottomPanel.add(lblMessage);

        // Create container for left and middle panels
        leftContainer = new JPanel(new GridLayout(1, 2, 0, 0));  // Use class variable
        leftContainer.add(leftPanel);
        leftContainer.add(middlePanel);

        // Main panel assembly
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(leftContainer, BorderLayout.WEST);
        mainPanel.add(centerScrollPane, BorderLayout.CENTER);  // FIX: Use centerScrollPane
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        frame.add(mainPanel);

        // EVENT LISTENERS

        // Browse button
        btnBrowse.addActionListener(e -> {
            //instantiate JFileChooser which allows user to select files
            JFileChooser fileChooser = new JFileChooser();
            //set file filter to only accept PDF files  
            fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
                @Override
                public boolean accept(File file) {
                    return file.isDirectory() || file.getName().toLowerCase().endsWith(".pdf");
                }

                @Override
                public String getDescription() {
                    return "PDF Files (*.pdf)";
                }
            });
            //show open dialog and capture the result
            int result = fileChooser.showOpenDialog(frame);
            //if user approved file selection
            if (result == JFileChooser.APPROVE_OPTION) {
                //store selected file
                File selectedFile = fileChooser.getSelectedFile();
                //update message label
                lblMessage.setText("Opening: " + selectedFile.getName());
                displayPDF(selectedFile);
            }
        });

        // Previous button
        btnPrevious.addActionListener(e -> {
            //
            if (currentPage > 0) {
                //decrement current page
                currentPage--;
                //display the page
                showPage(currentPage);
                //update button states
                updateNavigationButtons();
            }
        });

        // Next button
        btnNext.addActionListener(e -> {
            //the opposite of previous button
            if (currentPage < totalPages - 1) {
                currentPage++;
                showPage(currentPage);
                updateNavigationButtons();
            }
        });

        // Go to page button
        btnGoPage.addActionListener(e -> {
            try {
                //parse page number from text field(turns String to integer)
                //  and adjust for 0-based index by subtracting 1
                int pageNum = Integer.parseInt(txtPageNumber.getText()) - 1;
                //check if page number is valid
                if (pageNum >= 0 && pageNum < totalPages) {
                    currentPage = pageNum;
                    showPage(currentPage);
                    updateNavigationButtons();
                    txtPageNumber.setText(""); //clear text field
                } else {
                    JOptionPane.showMessageDialog(frame,
                        "Please enter a number between 1 and " + totalPages,
                        "Invalid Page", JOptionPane.WARNING_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame,
                    "Please enter a valid number",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Zoom In
        btnZoomIn.addActionListener(e -> {
            if (currentDocument != null) {
                //increase zoom scale
                zoomScale += 0.25f;
                if (zoomScale > 3.0f) {
                    zoomScale = 3.0f;
                }
                showPage(currentPage);
                updateStatusWithZoom();
            }
        });

        // Zoom Out
        btnZoomOut.addActionListener(e -> {
            if (currentDocument != null) {
                zoomScale -= 0.25f;
                if (zoomScale < 0.5f) {
                    zoomScale = 0.5f;
                }
                showPage(currentPage);
                updateStatusWithZoom();
            }
        });

        // Fit Width
        btnZoomFit.addActionListener(e -> {
            if (currentDocument != null) {
                try {
                    BufferedImage tempImage = currentRenderer.renderImage(currentPage, 1.0f);
                    int availableWidth = centerScrollPane.getViewport().getWidth() - 40;
                    zoomScale = (float) availableWidth / tempImage.getWidth();

                    if (zoomScale < 0.5f) zoomScale = 0.5f;
                    if (zoomScale > 3.0f) zoomScale = 3.0f;

                    showPage(currentPage);
                    lblMessage.setText("Zoom: Fit Width  |  Page " + (currentPage + 1) + " of " + totalPages);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        // Faculty selection
        cmbFaculty.addActionListener(e -> {
            //detect selected faculty
            String selected = (String) cmbFaculty.getSelectedItem();
            //clear previous departments
            departmentModel.clear();
            pdfListModel.clear();  // Clear PDFs when faculty changes

            if (selected.equals("Education")) {
                departmentModel.addElement("Teacher Education");
                departmentModel.addElement("Psychology");
                departmentModel.addElement("Languages");
            } else if (selected.equals("Science, Technology and Innovation")) {
                departmentModel.addElement("Computer Science");
                departmentModel.addElement("Mathematics");
                departmentModel.addElement("Physics");
            } else if (selected.equals("Environmental Sciences")) {
                departmentModel.addElement("Environmental Health");
                departmentModel.addElement("Aquaculture");
            } else if (selected.equals("Health Sciences")) {
                departmentModel.addElement("Nursing");
                departmentModel.addElement("Public Health");
            } else if (selected.equals("Humanities and Social Sciences")) {
                departmentModel.addElement("History");
                departmentModel.addElement("Sociology");
            } else if (selected.equals("Tourism, Hospitality and Management")) {
                departmentModel.addElement("Tourism Management");
                departmentModel.addElement("Hospitality Management");
            }
        });

        // Department selection
        lstDepartments.addListSelectionListener(e -> {
            //only respond when selection is finalized
            if (!e.getValueIsAdjusting()) {

                //get selected department and faculty
                String selectedDept = lstDepartments.getSelectedValue();
                String selectedFaculty = (String) cmbFaculty.getSelectedItem();

                if (selectedDept != null && !selectedFaculty.equals("Select Faculty...")) {
                    loadPDFsFromDepartment(selectedFaculty, selectedDept);
                }
            }
        });

        // PDF selection
        lstPDFs.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && currentPDFFiles != null) {
                int selectedIndex = lstPDFs.getSelectedIndex();
                if (selectedIndex >= 0 && selectedIndex < currentPDFFiles.length) {
                    File selectedFile = currentPDFFiles[selectedIndex];
                    displayPDF(selectedFile);
                }
            }
        });

        // Popup menu for PDF list
        JPopupMenu pdfPopup = new JPopupMenu();
        JMenuItem menuOpen = new JMenuItem("Open");
        JMenuItem menuShowPath = new JMenuItem("Show File Location");
        //add menu items to popup
        pdfPopup.add(menuOpen);
        pdfPopup.add(menuShowPath);
        lstPDFs.setComponentPopupMenu(pdfPopup);

        menuOpen.addActionListener(e -> {

            //get selected PDF index
            int index = lstPDFs.getSelectedIndex();
            if (index >= 0 && currentPDFFiles != null) {
                //open the selected PDF
                displayPDF(currentPDFFiles[index]);
            }
        });

        menuShowPath.addActionListener(e -> {
            //get selected PDF index
            int index = lstPDFs.getSelectedIndex();
            //show file path if valid
            if (index >= 0 && currentPDFFiles != null) {
                JOptionPane.showMessageDialog(frame,
                    "File location:\n" + currentPDFFiles[index].getAbsolutePath(),
                    "File Path", JOptionPane.INFORMATION_MESSAGE);
            }
        });


        // Full-screen button
        btnFullScreen.addActionListener(e -> {
            enterFullScreen();
        });

        // Exit full-screen button
        btnExitFullScreen.addActionListener(e -> {
            exitFullScreen();
        });
        // Make frame visible
        frame.setVisible(true);
    }



    private static void displayPDF(File pdfFile) {
        try {
            // Close previous document if any
            if (currentDocument != null) {
                currentDocument.close();
            }
            // Load new PDF document
            currentDocument = Loader.loadPDF(pdfFile);
            // Initialize renderer
            currentRenderer = new PDFRenderer(currentDocument);
            // Reset page state
            totalPages = currentDocument.getNumberOfPages();
            // Start at first page
            currentPage = 0;
            zoomScale = 1.0f;

            showPage(currentPage);
            updateNavigationButtons();
            updateStatusWithZoom();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "Error opening PDF: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // Show specified page
    private static void showPage(int pageNumber) {
        try {
            //render page to image
            BufferedImage image = currentRenderer.renderImage(pageNumber, zoomScale);
            //display image in center panel
            ImageIcon icon = new ImageIcon(image);
            JLabel imageLabel = new JLabel(icon);

            // Clear previous content
            centerPanel.removeAll();
            // Add new image
            centerPanel.setLayout(new BorderLayout());
            centerPanel.add(imageLabel, BorderLayout.CENTER);
            // Refresh panel
            centerPanel.revalidate();
            centerPanel.repaint();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "Error displaying page: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private static void updateNavigationButtons() {
        // Enable/disable buttons based on current page
        btnPrevious.setEnabled(currentPage > 0);
        // Enable next button if not on last page
        btnNext.setEnabled(currentPage < totalPages - 1);
    }

    private static void updateStatusWithZoom() {
        lblMessage.setText(String.format("Page %d of %d  |  Zoom: %d%%",
            currentPage + 1, totalPages, (int)(zoomScale * 100)));
    }

    private static void loadPDFsFromDepartment(String faculty, String department) {
        try {
            // Clear previous list
            pdfListModel.clear();
            currentPDFFiles = null;
            // Show loading message
            pdfListModel.addElement("Loading...");

            // Construct folder path
            String folderName = "Faculty_" + faculty.replace(" ", "_").replace(",", "");
            String deptName = department.replace(" ", "_");
            String path = "PDFs/" + folderName + "/" + deptName;

// Create File object
            File folder = new File(path);

            // Check if folder exists
            if (folder.exists() && folder.isDirectory()) {
                File[] pdfFiles = folder.listFiles((dir, name) ->
                    name.toLowerCase().endsWith(".pdf"));

                    // Sort files alphabetically
                if (pdfFiles != null && pdfFiles.length > 0) {
                    java.util.Arrays.sort(pdfFiles, (f1, f2) ->
                        f1.getName().compareToIgnoreCase(f2.getName()));

                    currentPDFFiles = pdfFiles;
                    pdfListModel.clear();

                    for (File file : pdfFiles) {
                        pdfListModel.addElement(formatFileName(file));
                    }
                    
                    // Update message
                    lblMessage.setText("Found " + pdfFiles.length + " file(s) in " + department);
                } else {
                    pdfListModel.clear();
                    pdfListModel.addElement("(No PDFs found)");
                    lblMessage.setText("No PDFs in " + department);
                }
            } else {
                pdfListModel.clear();
                pdfListModel.addElement("(Folder not found)");
                lblMessage.setText("Folder not found: " + path);
            }
        } catch (Exception e) {
            pdfListModel.clear();
            pdfListModel.addElement("(Error loading)");
            lblMessage.setText("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }


    // Format file name for display
    private static String formatFileName(File file) {
        // Remove extension and replace underscores
        String name = file.getName();

        // Remove .pdf extension
        if (name.toLowerCase().endsWith(".pdf")) {
            name = name.substring(0, name.length() - 4);
        }
        name = name.replace("_", " ");
        String size = formatFileSize(file.length());
        return name + "  (" + size + ")";
    }
    // Format file size in human-readable form(convert bytes to KB or MB)
    private static String formatFileSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.1f KB", bytes / 1024.0);
        } else {
            return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
        }
    }


    
    //Enter full-screen mode - hide navigation panels
    private static void enterFullScreen() {
        if (currentDocument == null) {
            JOptionPane.showMessageDialog(null,
                "Please open a PDF first!",
                "No PDF Open", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        isFullScreen = true;
        leftContainer.setVisible(false);  // Hide faculty/dept/PDF lists
        btnFullScreen.setVisible(false);
        btnExitFullScreen.setVisible(true);
        lblMessage.setText("Full Screen Mode  |  Page " + (currentPage + 1) + " of " + totalPages);
    }

    // Exit full-screen mode - show navigation panel
    private static void exitFullScreen() {
        isFullScreen = false;
        leftContainer.setVisible(true);  // Show faculty/dept/PDF lists
        btnFullScreen.setVisible(true);
        btnExitFullScreen.setVisible(false);
        updateStatusWithZoom();
    }

}