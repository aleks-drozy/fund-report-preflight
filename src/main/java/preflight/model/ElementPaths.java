package preflight.model;

import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/** Walks a slash-separated path of element names down from one element, as written in catalogue/fields.csv. */
public final class ElementPaths {

    private ElementPaths() {
    }

    /** Every element at the path below the start element, in document order. Repeated blocks give several. */
    public static List<Element> select(Element start, String path) {
        List<Element> current = List.of(start);
        for (String step : path.split("/")) {
            List<Element> next = new ArrayList<>();
            for (Element parent : current) {
                next.addAll(children(parent, step));
            }
            current = next;
        }
        return current;
    }

    /** The child elements of the parent with the given local name, in document order. */
    public static List<Element> children(Element parent, String name) {
        List<Element> found = new ArrayList<>();
        for (Node n = parent.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n instanceof Element e && name.equals(e.getLocalName())) {
                found.add(e);
            }
        }
        return found;
    }
}
