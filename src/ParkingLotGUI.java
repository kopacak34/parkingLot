import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collection;

public class ParkingLotGUI extends JFrame {
    private final DefaultListModel<String> waitingModel = new DefaultListModel<>();
    private final DefaultListModel<String> parkedModel = new DefaultListModel<>();
    private final DefaultListModel<String> leftModel = new DefaultListModel<>();

    public ParkingLotGUI(ParkingLot lot) {
        setTitle("Parkoviště");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(1, 3));
        setResizable(false);

        add(createPanel("Čekající auta", waitingModel));
        add(createPanel("Zaparkovaná auta", parkedModel));
        add(createPanel("Odjela / odmítnutá", leftModel));
    }

    private JPanel createPanel(String title, DefaultListModel<String> model) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(title, SwingConstants.CENTER), BorderLayout.NORTH);
        JList<String> list = new JList<>(model);
        JScrollPane scroll = new JScrollPane(list);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    public void updateLists(Collection<String> waiting, Collection<String> parked, Collection<String> left) {
        SwingUtilities.invokeLater(() -> {
            synchronized (waiting) { // nebo synchronized (this) pokud voláš z ParkingLot
                waitingModel.clear();
                new ArrayList<>(waiting).forEach(waitingModel::addElement);
            }
            synchronized (parked) {
                parkedModel.clear();
                new ArrayList<>(parked).forEach(parkedModel::addElement);
            }
            synchronized (left) {
                leftModel.clear();
                new ArrayList<>(left).forEach(leftModel::addElement);
            }
        });
    }

}
