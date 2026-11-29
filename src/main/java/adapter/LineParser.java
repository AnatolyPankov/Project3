package adapter;

import model.Order;

public interface LineParser {
    Order parse(String line);
}
