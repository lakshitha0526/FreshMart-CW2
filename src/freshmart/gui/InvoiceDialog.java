package freshmart.gui;

import freshmart.model.Invoice;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;

// Shows the detailed invoice of an order.
public class InvoiceDialog extends JDialog {

    public InvoiceDialog(Component parent, Invoice invoice) {
        super(SwingUtilities.getWindowAncestor(parent), "Invoice " + invoice.getInvoiceNumber(),
                ModalityType.APPLICATION_MODAL);
        JTextArea text = new JTextArea(invoice.toText());
        text.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        text.setEditable(false);
        text.setCaretPosition(0);

        JButton close = new JButton("Close");
        close.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(close);

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(new JScrollPane(text), BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);
        setSize(780, 640);
        setLocationRelativeTo(parent);
    }
}
