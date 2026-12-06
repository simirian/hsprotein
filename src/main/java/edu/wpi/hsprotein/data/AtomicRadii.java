package edu.wpi.hsprotein.data;

import java.util.Arrays;

/**
 * This class contains static functions to assist in getting atomic radii. Each
 * function expects the name of a side chain atom in the residue that it is
 * named after. If the atom is in the backbone, `bbRadius()` should be used
 * instead of the per-residue functions. If the atom name is not specified for
 * a function call the behavior is undefined, but an output of `-1` guarantees a
 * failure.
 */
final class AtomicRadiiConstants {
	/** Names of atoms associated with entries in the radii array. */
	public static String[] radname = new String[] { "HC", "C", "H", "O", "CO", "N", "S" };
	/** Radii of atom as named by the radname array. */
	public static double[] radii = new double[] { 1.1, 1.5, 1, 1.4, 1.3, 1.3, 1.75 };
	/** List of atoms in a residue backbone. */
	public static String[] backbone = new String[] { "C", "CA", "H", "HA", "N", "O" };

	/**
	 * Returns the radius of an element based on the element and what it's bonded to.
	 * Invalid inputs produce -1 as the output radius.
	 *
	 * <p>"HC": 1.1, "C": 1.5, "H": 1, "O": 1.4, "CO": 1.3, "N": 1.3, "S": 1.75</p>
	 *
	 * @param element The element to get the radius for, must be one of the strings above.
	 * @return The radius of the atom.
	 */
	public static double elementRadius(String element) {
		for (int i = 0; i < radname.length; ++i)
			if (radname[i] == element)
				return radii[i];
		return -1;
	}

	public static double bbRadius(String atom) {
		switch (atom) {
			case "C": return elementRadius("CO");
			case "CA": return elementRadius("C");
			case "H": return elementRadius("H");
			case "HA": return elementRadius("HC");
			case "N": return elementRadius("N");
			case "O": return elementRadius("O");
			default: return -1;
		}
	}

	public static double ala(String atom) {
		if (atom.startsWith("H"))
			return elementRadius("HC");
		if (atom == "CB")
			return elementRadius("C");
		return -1;
	}

	public static double cys(String atom) {
		if (atom == "HG") return elementRadius("H");
		if (atom.startsWith("H")) return elementRadius("HC");
		if (atom == "CB") return elementRadius("C");
		if (atom == "SG") return elementRadius("S");
		return -1;
	}

	public static double asp(String atom) {
		if (atom.startsWith("O")) return elementRadius("O");
		switch (atom) {
			case "HD2": return elementRadius("H");
			case "CB": return elementRadius("C");
			case "CG": return elementRadius("CO");
		}
		if (atom.startsWith("H")) return elementRadius("HC");
		return -1;
	}

	public static double glu(String atom) {
		if (atom == "HE2") return elementRadius("H");
		if (atom.startsWith("H")) return elementRadius("HC");
		if (atom == "CD") return elementRadius("CO");
		if (atom.startsWith("C")) return elementRadius("C");
		if (atom.startsWith("O")) return elementRadius("O");
		return -1;
	}

	public static double phe(String atom) {
		if (atom.startsWith("C")) return elementRadius("C");
		if (atom.startsWith("H")) return elementRadius("HC");
		return -1;
	}

	public static double his(String atom) {
		if (atom == "HE2") return elementRadius("H");
		if (atom.startsWith("H")) return elementRadius("HC");
		if (atom.startsWith("C")) return elementRadius("C");
		if (atom.startsWith("N")) return elementRadius("N");
		return -1;
	}

	public static double ile(String atom) {
		if (atom.startsWith("C")) return elementRadius("C");
		if (atom.startsWith("H")) return elementRadius("HC");
		return -1;
	}

	public static double lys(String atom) {
		if (atom.startsWith("HZ")) return elementRadius("H");
		if (atom.startsWith("H")) return elementRadius("HC");
		if (atom.startsWith("C")) return elementRadius("C");
		if (atom == "NZ") return elementRadius("N");
		return -1;
	}

	public static double leu(String atom) {
		if (atom.startsWith("C")) return elementRadius("C");
		if (atom.startsWith("H")) return elementRadius("HC");
		return -1;
	}

	public static double met(String atom) {
		if (atom.startsWith("C")) return elementRadius("C");
		if (atom.startsWith("H")) return elementRadius("HC");
		if (atom == "SD") return elementRadius("S");
		return -1;
	}

	public static double asn(String atom) {
		if (atom.startsWith("HB")) return elementRadius("HC");
		if (atom.startsWith("H")) return elementRadius("H");
		switch (atom) {
			case "CB": return elementRadius("C");
			case "CG": return elementRadius("CO");
			case "OD1": return elementRadius("O");
			case "ND2": return elementRadius("N");
		}
		return -1;
	}

	public static double gln(String atom) {
		if (atom.startsWith("HZ")) return elementRadius("H");
		if (atom.startsWith("H")) return elementRadius("HC");
		switch (atom) {
			case "CD": return elementRadius("CO");
			case "OE1": return elementRadius("O");
			case "NE2": return elementRadius("N");
		}
		if (atom.startsWith("C")) return elementRadius("C");
		return -1;
	}

	public static double arg(String atom) {
		if (atom.startsWith("H")) {
			if (atom.charAt(1) > 'D') return elementRadius("H");
			return elementRadius("HC");
		}
		if (atom.startsWith("C")) return elementRadius("C");
		if (atom.startsWith("N")) return elementRadius("N");
		return -1;
	}

	public static double ser(String atom) {
		if (atom == "HG") return elementRadius("H");
		if (atom.startsWith("H")) return elementRadius("HC");
		if (atom == "OG") return elementRadius("O");
		if (atom == "CB") return elementRadius("CO");
		return -1;
	}

	public static double thr(String atom) {
		if (atom == "HG1") return elementRadius("H");
		if (atom.startsWith("H")) return elementRadius("HC");
		if (atom == "OG1") return elementRadius("O");
		if (atom == "CB") return elementRadius("CB");
		if (atom == "CG2") return elementRadius("C");
		return -1;
	}

	public static double val(String atom) {
		if (atom.startsWith("C")) return elementRadius("C");
		if (atom.startsWith("H")) return elementRadius("HC");
		return -1;
	}

	public static double trp(String atom) {
		if (atom == "HE1") return elementRadius("H");
		if (atom.startsWith("H")) return elementRadius("HC");
		if (atom.startsWith("C")) return elementRadius("C");
		if (atom == "NE1") return elementRadius("N");
		return -1;
	}

	public static double tyr(String atom) {
		if (atom == "HH") return elementRadius("H");
		if (atom.startsWith("H")) return elementRadius("HC");
		if (atom == "CZ") return elementRadius("CO");
		if (atom.startsWith("C")) return elementRadius("C");
		if (atom == "OH") return elementRadius("O");
		return -1;
	}
}

/**
 * AtomicRadii
 */
public final class AtomicRadii {
	/**
	 * Gets the radius of an atom in a residue based on the expected connectivity
	 * of that atom in that residue.
	 * @param residue The PDB name of the residue the atom is a part of.
	 * @param atom The name of the atom to get the radius of.
	 * @returns The radius of the atom or -1 on failure.
	 */
	public static double getRadius(String residue, String atom) {
		if (Arrays.asList(AtomicRadiiConstants.backbone).contains(atom))
			return AtomicRadiiConstants.bbRadius(atom);
		switch (residue.toLowerCase()) {
			case "ala": return AtomicRadiiConstants.ala(atom);
			case "cys": return AtomicRadiiConstants.cys(atom);
			case "asp": return AtomicRadiiConstants.asp(atom);
			case "glu": return AtomicRadiiConstants.glu(atom);
			case "phe": return AtomicRadiiConstants.phe(atom);
			case "his": return AtomicRadiiConstants.his(atom);
			case "ile": return AtomicRadiiConstants.ile(atom);
			case "lys": return AtomicRadiiConstants.lys(atom);
			case "leu": return AtomicRadiiConstants.leu(atom);
			case "met": return AtomicRadiiConstants.met(atom);
			case "asn": return AtomicRadiiConstants.asn(atom);
			case "gln": return AtomicRadiiConstants.gln(atom);
			case "arg": return AtomicRadiiConstants.arg(atom);
			case "ser": return AtomicRadiiConstants.ser(atom);
			case "thr": return AtomicRadiiConstants.thr(atom);
			case "val": return AtomicRadiiConstants.val(atom);
			case "trp": return AtomicRadiiConstants.trp(atom);
			case "tyr": return AtomicRadiiConstants.tyr(atom);
			default: return -1;
		}
	}
}
