package edu.wpi.hsprotein.rotations;

import java.util.LinkedList;

import org.biojava.nbio.structure.Atom;
import org.biojava.nbio.structure.Calc;
import org.biojava.nbio.structure.Chain;
import org.biojava.nbio.structure.Group;
import org.biojava.nbio.structure.GroupType;

import edu.wpi.hsprotein.data.DihedralAngle;

public final class CalcEnergy {
	/**
	 * Gets the energy of a pair of atoms using the hard sphere model.
	 * @param a1 The first atom to check.
	 * @param a2 The second atom to check.
	 * @return The energy of interaction.
	 */
	static double getEnergy(AtomRadius a1, AtomRadius a2) {
		double distance = Calc.getDistanceFast(a1.atom(), a2.atom());
		double rsum = a1.radius() + a2.radius();
		rsum *= rsum;
		if (distance > rsum)
			return 0.0;
		return Math.pow(1 - Math.pow(distance / rsum, 3), 2);
	}

	/**
	 * Calculates the energy of an atom's clashes within a single chain.
	 * @param atom The name of the atom which might clash with the rest of the structure.
	 * @param clashes The atoms of the same residue which the atom might clash with, supplied by a {@link DihedralAngle}.
	 * @return The energy of the atom's interaction with the rest of the chain.
	 */
	static double calculateEnergy(AtomRadius atom, AtomRadius[] clashes) {
		double energy = 0.0;
		for (AtomRadius clash : clashes)
			energy += getEnergy(atom, clash);
		return energy;
	}

	/**
	 * Gets atoms near a central atom.
	 * @param center The center point around which to filter atoms.
	 * @param radius The radius around the center point to keep atoms.
	 * @param chain The chain from which atoms should be found.
	 * @returns All the atoms in the chain within radius of the center atom.
	 */
	static Atom[] getNearAtoms(Atom center, double radius, Chain chain) {
		LinkedList<Atom> list = new LinkedList<Atom>();
		radius = radius * radius;
		for (Group group : chain.getAtomGroups(GroupType.AMINOACID))
			for (Atom atom : group.getAtoms())
				if (Calc.getDistanceFast(center, atom) <= radius)
					list.add(atom);
		return list.toArray(Atom[]::new);
	}
}
