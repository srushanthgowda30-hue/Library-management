package com.mycompany.librarybookmanagement;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;

public class LibraryBookManagement extends JFrame {

    private enum FilterMode {
        ALL, AVAILABLE, CHECKED_OUT
    }

    private static final Color VOID_BG = new Color(9, 9, 11);
    private static final Color CARD_BG = new Color(17, 17, 21);
    private static final Color HAIRLINE = new Color(39, 39, 42);
    private static final Color HAIRLINE_BRIGHT = new Color(63, 63, 70);

    private static final Color INK_PRIMARY = new Color(250, 250, 250);
    private static final Color INK_SECONDARY = new Color(161, 161, 170);
    private static final Color INK_MUTED = new Color(113, 113, 122);

    private static final Color EMERALD_FG = new Color(52, 211, 153);
    private static final Color EMERALD_BG = new Color(6, 78, 59, 125);
    private static final Color AMBER_FG = new Color(251, 191, 36);
    private static final Color AMBER_BG = new Color(120, 53, 15, 125);
    private static final Color ROSE_FG = new Color(251, 113, 133);
    private static final Color INDIGO_ACCENT = new Color(99, 102, 241);
    private static final Color INDIGO_HOVER = new Color(79, 70, 229);

    private static final Font FONT_BRAND = new Font("SansSerif", Font.BOLD, 21);
    private static final Font FONT_TAGLINE = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font FONT_BOOK_TITLE = new Font("SansSerif", Font.BOLD, 15);
    private static final Font FONT_AUTHOR = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_META = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font FONT_MONO_BADGE = new Font("Monospaced", Font.BOLD, 11);
    private static final Font FONT_PILL = new Font("SansSerif", Font.BOLD, 11);
    private static final Font FONT_UI = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_UI_BOLD = new Font("SansSerif", Font.BOLD, 13);

    private final Library library = new Library();
    private final JPanel gridContainer = new JPanel();
    private final JScrollPane scrollPane;

    private final JComboBox<String> searchScope = new JComboBox<>(
            new String[]{"All Fields", "ID", "Title", "Author"}
    );
    private final JTextField searchBox = createPlaceholderSearchField("Search title, author, or ID...");
    private final JButton clearBtn = createSmallActionButton("×");
    private final JLabel countSummaryLabel = new JLabel();

    private final JButton tabAll = createFilterTab("All Books");
    private final JButton tabAvailable = createFilterTab("Available");
    private final JButton tabCheckedOut = createFilterTab("Checked Out");

    private FilterMode activeFilter = FilterMode.ALL;

    public LibraryBookManagement() {
        super("BookDeck — Library Management");
        seedSampleData();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1160, 700);
        setMinimumSize(new Dimension(900, 540));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(VOID_BG);
        root.setBorder(new EmptyBorder(18, 22, 18, 22));
        setContentPane(root);

        root.add(buildTopBar(), BorderLayout.NORTH);

        gridContainer.setBackground(VOID_BG);
        gridContainer.setBorder(new EmptyBorder(2, 0, 12, 0));

        scrollPane = new JScrollPane(
                gridContainer,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );
        scrollPane.setBorder(null);
        scrollPane.setBackground(VOID_BG);
        scrollPane.getViewport().setBackground(VOID_BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                renderBooks();
            }
        });

        root.add(scrollPane, BorderLayout.CENTER);
        renderBooks();
    }

    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);

        JPanel brandStack = new JPanel(new BorderLayout(0, 2));
        brandStack.setOpaque(false);
        JLabel brand = new JLabel("BOOKDECK");
        brand.setFont(FONT_BRAND);
        brand.setForeground(INK_PRIMARY);

        JLabel tagline = new JLabel("Catalog • credentialed checkouts • live search");
        tagline.setFont(FONT_TAGLINE);
        tagline.setForeground(INK_MUTED);

        brandStack.add(brand, BorderLayout.NORTH);
        brandStack.add(tagline, BorderLayout.SOUTH);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);

        JButton membersBtn = createSmallActionButton("Members");
        membersBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HAIRLINE_BRIGHT),
                new EmptyBorder(8, 14, 8, 14)
        ));
        membersBtn.addActionListener(e -> openMembersDialog());

        JButton newBookBtn = createPrimaryButton("+ Add Book");
        newBookBtn.addActionListener(e -> openAddBookDialog());

        rightActions.add(membersBtn);
        rightActions.add(newBookBtn);

        headerRow.add(brandStack, BorderLayout.WEST);
        headerRow.add(rightActions, BorderLayout.EAST);

        JPanel controlStrip = new JPanel(new BorderLayout(12, 8));
        controlStrip.setBackground(CARD_BG);
        controlStrip.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HAIRLINE),
                new EmptyBorder(10, 14, 10, 14)
        ));

        JPanel tabsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tabsPanel.setOpaque(false);
        tabAll.addActionListener(e -> setFilter(FilterMode.ALL));
        tabAvailable.addActionListener(e -> setFilter(FilterMode.AVAILABLE));
        tabCheckedOut.addActionListener(e -> setFilter(FilterMode.CHECKED_OUT));
        tabsPanel.add(tabAll);
        tabsPanel.add(tabAvailable);
        tabsPanel.add(tabCheckedOut);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Search");
        searchLabel.setFont(FONT_UI_BOLD);
        searchLabel.setForeground(INK_SECONDARY);
        searchLabel.setBorder(new EmptyBorder(0, 0, 0, 2));

        searchScope.setFont(FONT_UI);
        searchScope.setBackground(VOID_BG);
        searchScope.setForeground(INK_PRIMARY);
        searchScope.addActionListener(e -> renderBooks());

        searchBox.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                clearBtn.setEnabled(!searchBox.getText().isEmpty());
                renderBooks();
            }
        });

        clearBtn.setEnabled(false);
        clearBtn.setToolTipText("Clear search");
        clearBtn.addActionListener(e -> {
            searchBox.setText("");
            clearBtn.setEnabled(false);
            renderBooks();
            searchBox.repaint();
        });

        countSummaryLabel.setFont(FONT_MONO_BADGE);
        countSummaryLabel.setForeground(INK_SECONDARY);
        countSummaryLabel.setBorder(new EmptyBorder(0, 6, 0, 0));

        searchPanel.add(searchLabel);
        searchPanel.add(searchScope);
        searchPanel.add(searchBox);
        searchPanel.add(clearBtn);
        searchPanel.add(countSummaryLabel);

        controlStrip.add(tabsPanel, BorderLayout.WEST);
        controlStrip.add(searchPanel, BorderLayout.EAST);

        top.add(headerRow, BorderLayout.NORTH);
        top.add(controlStrip, BorderLayout.SOUTH);
        return top;
    }

    private JTextField createPlaceholderSearchField(String placeholder) {
        JTextField tf = new JTextField(21) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(INK_MUTED);
                    g2.setFont(getFont());
                    Insets ins = getInsets();
                    int y = (getHeight() - g2.getFontMetrics().getHeight()) / 2 + g2.getFontMetrics().getAscent();
                    g2.drawString(placeholder, ins.left, y);
                    g2.dispose();
                }
            }
        };
        tf.setFont(FONT_UI);
        tf.setBackground(VOID_BG);
        tf.setForeground(INK_PRIMARY);
        tf.setCaretColor(INK_PRIMARY);
        tf.setToolTipText(placeholder);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HAIRLINE_BRIGHT),
                new EmptyBorder(6, 10, 6, 10)
        ));
        return tf;
    }

    private void setFilter(FilterMode mode) {
        this.activeFilter = mode;
        renderBooks();
    }

    private void updateTabStyles() {
        styleTab(tabAll, activeFilter == FilterMode.ALL);
        styleTab(tabAvailable, activeFilter == FilterMode.AVAILABLE);
        styleTab(tabCheckedOut, activeFilter == FilterMode.CHECKED_OUT);
    }

    private void styleTab(JButton tab, boolean active) {
        tab.setBackground(active ? new Color(39, 39, 42) : CARD_BG);
        tab.setForeground(active ? INK_PRIMARY : INK_MUTED);
        tab.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(active ? HAIRLINE_BRIGHT : HAIRLINE),
                new EmptyBorder(6, 12, 6, 12)
        ));
        tab.repaint();
    }

    private void renderBooks() {
        updateTabStyles();

        String query = searchBox.getText().trim().toLowerCase();
        String scope = (String) searchScope.getSelectedItem();

        List<Book> all = library.getAllBooks();
        long availableCount = all.stream().filter(Book::isAvailable).count();
        long checkedOutCount = all.size() - availableCount;

        List<Book> filtered = new ArrayList<>();
        for (Book b : all) {
            boolean statusOk = switch (activeFilter) {
                case ALL -> true;
                case AVAILABLE -> b.isAvailable();
                case CHECKED_OUT -> !b.isAvailable();
            };
            if (!statusOk) {
                continue;
            }
            if (query.isEmpty() || matchesScope(b, query, scope)) {
                filtered.add(b);
            }
        }

        countSummaryLabel.setText(String.format(
                "%d/%d SHOWN  •  %d AVAIL  •  %d OUT",
                filtered.size(), all.size(), availableCount, checkedOutCount
        ));

        int viewportWidth = scrollPane.getViewport().getWidth();
        if (viewportWidth <= 0) {
            viewportWidth = getWidth() - 48;
        }
        int cols = Math.max(1, Math.min(3, (viewportWidth + 14) / 320));

        gridContainer.removeAll();

        if (filtered.isEmpty()) {
            gridContainer.setLayout(new BorderLayout());
            JLabel emptyMsg = new JLabel("No books match your current filter or search.", SwingConstants.CENTER);
            emptyMsg.setFont(FONT_UI);
            emptyMsg.setForeground(INK_MUTED);
            emptyMsg.setBorder(new EmptyBorder(60, 20, 60, 20));
            gridContainer.add(emptyMsg, BorderLayout.CENTER);
        } else {
            gridContainer.setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;

            int row = 0;
            int col = 0;
            for (Book book : filtered) {
                gbc.gridx = col;
                gbc.gridy = row;
                gbc.insets = new Insets(0, 0, 14, col == cols - 1 ? 0 : 14);
                gridContainer.add(createBookCard(book), gbc);

                col++;
                if (col >= cols) {
                    col = 0;
                    row++;
                }
            }

            if (col > 0) {
                for (int c = col; c < cols; c++) {
                    gbc.gridx = c;
                    gbc.gridy = row;
                    gbc.insets = new Insets(0, 0, 14, c == cols - 1 ? 0 : 14);
                    JPanel filler = new JPanel();
                    filler.setOpaque(false);
                    gridContainer.add(filler, gbc);
                }
                row++;
            }

            GridBagConstraints glue = new GridBagConstraints();
            glue.gridx = 0;
            glue.gridy = row;
            glue.gridwidth = cols;
            glue.weighty = 1.0;
            glue.fill = GridBagConstraints.BOTH;
            JPanel vGlue = new JPanel();
            vGlue.setOpaque(false);
            gridContainer.add(vGlue, glue);
        }

        gridContainer.revalidate();
        gridContainer.repaint();
    }

    private boolean matchesScope(Book b, String needle, String scope) {
        return switch (scope) {
            case "ID" -> b.getId().toLowerCase().contains(needle);
            case "Title" -> b.getTitle().toLowerCase().contains(needle);
            case "Author" -> b.getAuthor().toLowerCase().contains(needle);
            default -> b.getId().toLowerCase().contains(needle)
                    || b.getTitle().toLowerCase().contains(needle)
                    || b.getAuthor().toLowerCase().contains(needle);
        };
    }

    private JPanel createBookCard(Book book) {
        boolean avail = book.isAvailable();
        Color accent = avail ? EMERALD_FG : AMBER_FG;
        Color pillBg = avail ? EMERALD_BG : AMBER_BG;

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 1, 1, 1, accent),
                new EmptyBorder(12, 15, 12, 15)
        ));

        JPanel metaRow = new JPanel(new BorderLayout());
        metaRow.setOpaque(false);
        metaRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JLabel idBadge = new JLabel(book.getId());
        idBadge.setFont(FONT_MONO_BADGE);
        idBadge.setForeground(INK_SECONDARY);
        idBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HAIRLINE),
                new EmptyBorder(2, 7, 2, 7)
        ));

        JLabel statusPill = new JLabel(avail ? "AVAILABLE" : "CHECKED OUT") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(pillBg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        statusPill.setFont(FONT_PILL);
        statusPill.setForeground(accent);
        statusPill.setBorder(new EmptyBorder(3, 9, 3, 9));

        metaRow.add(idBadge, BorderLayout.WEST);
        metaRow.add(statusPill, BorderLayout.EAST);

        JLabel titleLbl = new JLabel(book.getTitle());
        titleLbl.setFont(FONT_BOOK_TITLE);
        titleLbl.setForeground(INK_PRIMARY);
        titleLbl.setToolTipText(book.getTitle());

        JLabel authorLbl = new JLabel(book.getAuthor());
        authorLbl.setFont(FONT_AUTHOR);
        authorLbl.setForeground(INK_SECONDARY);

        JLabel loanInfoLbl = new JLabel(avail
                ? "Ready for checkout"
                : "Borrowed by " + book.getBorrowedByName() + " (" + book.getBorrowedById() + ") • Due " + book.getDueDate());
        loanInfoLbl.setFont(FONT_META);
        loanInfoLbl.setForeground(avail ? INK_MUTED : AMBER_FG);

        JPanel divider = new JPanel();
        divider.setBackground(HAIRLINE);
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        JPanel actionRow = new JPanel(new BorderLayout());
        actionRow.setOpaque(false);
        actionRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        JButton removeBtn = new JButton("Remove");
        removeBtn.setFont(FONT_UI);
        removeBtn.setForeground(INK_MUTED);
        removeBtn.setContentAreaFilled(false);
        removeBtn.setBorderPainted(false);
        removeBtn.setFocusPainted(false);
        removeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        removeBtn.addActionListener(e -> {
            library.removeBook(book.getId());
            renderBooks();
        });
        removeBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                removeBtn.setForeground(ROSE_FG);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                removeBtn.setForeground(INK_MUTED);
            }
        });

        JButton toggleBtn = new JButton(avail ? "Borrow Book" : "Return Book");
        toggleBtn.setFont(FONT_UI_BOLD);
        toggleBtn.setForeground(avail ? INK_PRIMARY : AMBER_FG);
        toggleBtn.setBackground(avail ? new Color(39, 39, 42) : new Color(41, 31, 14));
        toggleBtn.setFocusPainted(false);
        toggleBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggleBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(avail ? HAIRLINE_BRIGHT : AMBER_FG),
                new EmptyBorder(5, 12, 5, 12)
        ));
        toggleBtn.addActionListener(e -> {
            if (book.isAvailable()) {
                openBorrowDialog(book);
            } else {
                openReturnDialog(book);
            }
        });

        actionRow.add(removeBtn, BorderLayout.WEST);
        actionRow.add(toggleBtn, BorderLayout.EAST);

        metaRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        authorLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        loanInfoLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(metaRow);
        card.add(Box.createVerticalStrut(10));
        card.add(titleLbl);
        card.add(Box.createVerticalStrut(3));
        card.add(authorLbl);
        card.add(Box.createVerticalStrut(8));
        card.add(loanInfoLbl);
        card.add(Box.createVerticalStrut(10));
        card.add(divider);
        card.add(Box.createVerticalStrut(10));
        card.add(actionRow);

        return card;
    }

    private void openAddBookDialog() {
        JDialog dialog = new JDialog(this, "Add New Book", true);
        dialog.setSize(420, 250);
        dialog.setLocationRelativeTo(this);

        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBackground(CARD_BG);
        content.setBorder(new EmptyBorder(18, 20, 18, 20));
        dialog.setContentPane(content);

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setOpaque(false);

        JTextField idInput = createDialogField("e.g. B104");
        JTextField titleInput = createDialogField("Book title");
        JTextField authorInput = createDialogField("Author name");

        form.add(createFieldLabel("Book ID"));
        form.add(idInput);
        form.add(createFieldLabel("Title"));
        form.add(titleInput);
        form.add(createFieldLabel("Author"));
        form.add(authorInput);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);

        JButton cancel = createFilterTab("Cancel");
        cancel.setForeground(INK_SECONDARY);
        cancel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HAIRLINE),
                new EmptyBorder(7, 14, 7, 14)
        ));
        cancel.addActionListener(e -> dialog.dispose());

        JButton save = createPrimaryButton("Save Book");
        save.addActionListener(e -> {
            if (library.addBook(idInput.getText(), titleInput.getText(), authorInput.getText())) {
                dialog.dispose();
                renderBooks();
            } else {
                JOptionPane.showMessageDialog(
                        dialog,
                        "Enter non-empty ID, Title, and Author with a unique Book ID.",
                        "Cannot Add Book",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        });

        buttons.add(cancel);
        buttons.add(save);

        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void openBorrowDialog(Book book) {
        JDialog dialog = new JDialog(this, "Borrow Credentials — " + book.getId(), true);
        dialog.setSize(450, 310);
        dialog.setLocationRelativeTo(this);

        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBackground(CARD_BG);
        content.setBorder(new EmptyBorder(18, 20, 18, 20));
        dialog.setContentPane(content);

        JPanel topInfo = new JPanel(new BorderLayout(0, 3));
        topInfo.setOpaque(false);
        JLabel bookSummary = new JLabel("Book: " + book.getTitle() + " (" + book.getId() + ")");
        bookSummary.setFont(FONT_UI_BOLD);
        bookSummary.setForeground(INK_PRIMARY);
        JLabel hintLbl = new JLabel("Sample IDs: MEM01 (PIN 1111), MEM02 (PIN 2222), MEM03 (PIN 3333)");
        hintLbl.setFont(FONT_META);
        hintLbl.setForeground(INK_MUTED);
        topInfo.add(bookSummary, BorderLayout.NORTH);
        topInfo.add(hintLbl, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setOpaque(false);

        JTextField memberIdField = createDialogField("e.g. MEM01");
        JPasswordField pinField = createDialogPinField();
        JSpinner daysSpinner = new JSpinner(new SpinnerNumberModel(14, 1, 60, 1));
        daysSpinner.setFont(FONT_UI);

        form.add(createFieldLabel("Member ID"));
        form.add(memberIdField);
        form.add(createFieldLabel("Member PIN"));
        form.add(pinField);
        form.add(createFieldLabel("Loan Days"));
        form.add(daysSpinner);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);

        JButton cancel = createFilterTab("Cancel");
        cancel.setForeground(INK_SECONDARY);
        cancel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HAIRLINE),
                new EmptyBorder(7, 14, 7, 14)
        ));
        cancel.addActionListener(e -> dialog.dispose());

        JButton confirm = createPrimaryButton("Confirm Borrow");
        confirm.addActionListener(e -> {
            String pin = new String(pinField.getPassword());
            int days = (Integer) daysSpinner.getValue();
            String error = library.borrowBook(book.getId(), memberIdField.getText(), pin, days);
            if (error == null) {
                dialog.dispose();
                renderBooks();
                JOptionPane.showMessageDialog(
                        this,
                        "Borrowed \"" + book.getTitle() + "\" to " + book.getBorrowedByName()
                                + " (Due: " + book.getDueDate() + ").",
                        "Checkout Approved",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(dialog, error, "Credential Check Failed", JOptionPane.WARNING_MESSAGE);
            }
        });

        buttons.add(cancel);
        buttons.add(confirm);

        content.add(topInfo, BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void openReturnDialog(Book book) {
        JDialog dialog = new JDialog(this, "Return Verification — " + book.getId(), true);
        dialog.setSize(440, 260);
        dialog.setLocationRelativeTo(this);

        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBackground(CARD_BG);
        content.setBorder(new EmptyBorder(18, 20, 18, 20));
        dialog.setContentPane(content);

        JLabel infoLbl = new JLabel(
                "<html>Checked out to <b>" + escapeHtml(book.getBorrowedByName())
                + "</b> (" + escapeHtml(book.getBorrowedById()) + ") • Due " + book.getDueDate() + "</html>"
        );
        infoLbl.setFont(FONT_UI);
        infoLbl.setForeground(AMBER_FG);

        JPanel form = new JPanel(new GridLayout(2, 2, 10, 10));
        form.setOpaque(false);

        JTextField memberIdField = createDialogField("Enter borrower Member ID");
        JPasswordField pinField = createDialogPinField();

        form.add(createFieldLabel("Member ID"));
        form.add(memberIdField);
        form.add(createFieldLabel("Member PIN"));
        form.add(pinField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);

        JButton cancel = createFilterTab("Cancel");
        cancel.setForeground(INK_SECONDARY);
        cancel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HAIRLINE),
                new EmptyBorder(7, 14, 7, 14)
        ));
        cancel.addActionListener(e -> dialog.dispose());

        JButton confirm = createPrimaryButton("Confirm Return");
        confirm.addActionListener(e -> {
            String pin = new String(pinField.getPassword());
            String error = library.returnBook(book.getId(), memberIdField.getText(), pin);
            if (error == null) {
                dialog.dispose();
                renderBooks();
                JOptionPane.showMessageDialog(
                        this,
                        "\"" + book.getTitle() + "\" returned and marked Available.",
                        "Return Complete",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(dialog, error, "Return Verification Failed", JOptionPane.WARNING_MESSAGE);
            }
        });

        buttons.add(cancel);
        buttons.add(confirm);

        content.add(infoLbl, BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void openMembersDialog() {
        JDialog dialog = new JDialog(this, "Registered Members & Registration", true);
        dialog.setSize(520, 380);
        dialog.setLocationRelativeTo(this);

        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBackground(CARD_BG);
        content.setBorder(new EmptyBorder(18, 20, 18, 20));
        dialog.setContentPane(content);

        JTextArea rosterArea = new JTextArea();
        rosterArea.setEditable(false);
        rosterArea.setFont(FONT_MONO_BADGE);
        rosterArea.setBackground(VOID_BG);
        rosterArea.setForeground(INK_SECONDARY);
        rosterArea.setBorder(new EmptyBorder(10, 12, 10, 12));

        Runnable refreshRoster = () -> {
            StringBuilder sb = new StringBuilder("REGISTERED MEMBERS\n\n");
            for (Library.Member m : library.getAllMembers()) {
                sb.append(String.format("• %-8s | %-20s | PIN: protected%n", m.getId(), m.getName()));
            }
            sb.append("\nSample credentials: MEM01 / 1111, MEM02 / 2222, MEM03 / 3333");
            rosterArea.setText(sb.toString());
        };
        refreshRoster.run();

        JPanel regForm = new JPanel(new GridLayout(3, 2, 8, 8));
        regForm.setOpaque(false);
        JTextField newId = createDialogField("e.g. MEM04");
        JTextField newName = createDialogField("Full name");
        JPasswordField newPin = createDialogPinField();
        newPin.setToolTipText("At least 4 characters");

        regForm.add(createFieldLabel("New Member ID"));
        regForm.add(newId);
        regForm.add(createFieldLabel("Member Name"));
        regForm.add(newName);
        regForm.add(createFieldLabel("Set PIN (4+ chars)"));
        regForm.add(newPin);

        JPanel south = new JPanel(new BorderLayout(0, 10));
        south.setOpaque(false);
        south.add(regForm, BorderLayout.CENTER);

        JButton regBtn = createPrimaryButton("Register Member");
        regBtn.addActionListener(e -> {
            String pin = new String(newPin.getPassword());
            if (library.registerMember(newId.getText(), newName.getText(), pin)) {
                newId.setText("");
                newName.setText("");
                newPin.setText("");
                refreshRoster.run();
                JOptionPane.showMessageDialog(dialog, "Member registered successfully.");
            } else {
                JOptionPane.showMessageDialog(
                        dialog,
                        "Provide unique Member ID, Name, and a PIN of at least 4 characters.",
                        "Registration Failed",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        });
        south.add(regBtn, BorderLayout.SOUTH);

        content.add(new JScrollPane(rosterArea), BorderLayout.CENTER);
        content.add(south, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_UI_BOLD);
        lbl.setForeground(INK_SECONDARY);
        return lbl;
    }

    private JTextField createDialogField(String placeholder) {
        JTextField tf = new JTextField();
        tf.setFont(FONT_UI);
        tf.setBackground(VOID_BG);
        tf.setForeground(INK_PRIMARY);
        tf.setCaretColor(INK_PRIMARY);
        tf.setToolTipText(placeholder);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HAIRLINE_BRIGHT),
                new EmptyBorder(6, 9, 6, 9)
        ));
        return tf;
    }

    private JPasswordField createDialogPinField() {
        JPasswordField pf = new JPasswordField();
        pf.setFont(FONT_UI);
        pf.setBackground(VOID_BG);
        pf.setForeground(INK_PRIMARY);
        pf.setCaretColor(INK_PRIMARY);
        pf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HAIRLINE_BRIGHT),
                new EmptyBorder(6, 9, 6, 9)
        ));
        return pf;
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_UI_BOLD);
        btn.setForeground(INK_PRIMARY);
        btn.setBackground(INDIGO_ACCENT);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                JButton b = (JButton) c;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(b.getModel().isPressed() ? INDIGO_HOVER : INDIGO_ACCENT);
                g2.fillRoundRect(0, 0, b.getWidth(), b.getHeight(), 8, 8);
                g2.dispose();
                super.paint(g, c);
            }
        });
        return btn;
    }

    private JButton createSmallActionButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_UI_BOLD);
        btn.setForeground(INK_SECONDARY);
        btn.setBackground(VOID_BG);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HAIRLINE_BRIGHT),
                new EmptyBorder(4, 9, 4, 9)
        ));
        return btn;
    }

    private JButton createFilterTab(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_UI_BOLD);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private static String escapeHtml(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void seedSampleData() {
        library.registerMember("MEM01", "Aarav Sharma", "1111");
        library.registerMember("MEM02", "Meera Krishnan", "2222");
        library.registerMember("MEM03", "Karthik Gowda", "3333");

        library.addBook("B101", "Clean Code", "Robert C. Martin");
        library.addBook("B102", "Effective Java", "Joshua Bloch");
        library.addBook("B103", "Introduction to Algorithms", "Thomas H. Cormen");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryBookManagement().setVisible(true));
    }
}