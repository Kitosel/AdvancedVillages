package pl.kiosel.villages.addons.tablist;

import java.util.Arrays;
import java.util.Objects;

record TablistView(String[] cells, String header, String footer) {

	boolean hasSameContent(TablistView other) {
		return other != null
				&& Arrays.equals(this.cells, other.cells)
				&& Objects.equals(this.header, other.header)
				&& Objects.equals(this.footer, other.footer);
	}
}
