import csv
import os
from argparse import ArgumentParser

import matplotlib.pyplot as plt
import numpy as np
from matplotlib.axes import Axes

indir: str
outdir: str
reference: str | None

resnames = [
    "ala",
    "cys",
    "asp",
    "glu",
    "phe",
    "his",
    "ile",
    "lys",
    "leu",
    "met",
    "asn",
    "gln",
    "arg",
    "ser",
    "thr",
    "val",
    "trp",
    "tyr",
]


def add_to_heatmap(heatmap: np.ndarray | None, batch: list[list[float]]) -> np.ndarray | None:
    """
    Adds batch entries to a heatmap.

    heatmap: Numpy array of shape (72, 72) which will be added to.
    batch: List of entries, each entry is a residue and each residue is a list
           of angles. There should be at least two angles per residue.
    """
    if min([len(x) for x in batch]) < 2:
        return None
    if heatmap is None:
        heatmap = np.zeros((72, 72))
    count = len(batch)
    for entry in batch:
        a1 = int(entry[0] / 5)
        a2 = int(entry[1] / 5)
        heatmap[a2][a1] += 1 / count
    return heatmap


def add_to_angles(angles: np.ndarray | None, batch: list[list[float]]) -> np.ndarray | None:
    """
    Adds batch entries to the angle counts.

    angles: Numpy array of shape (72, x) where x is the length of batch[0].
    batch: List of entries, each entry is a residue and each residue is a list
           of angles. Each residue should have the same number of angles.
    """
    if angles is None:
        angles = np.zeros((72, len(batch[0])))
    count = len(batch)
    for entry in batch:
        for angle in range(len(entry)):
            a = int(entry[angle] / 5)
            angles[a][angle] += 1 / count
    return angles


def add_to_error(
    error: list[list[float]] | None,
    batch: list[list[float]],
    struct: str,
    res: str,
    resnum: str,
) -> list[list[float]] | None:
    """
    error: Array of error values which will be updated. This is a per-residue
           value with shape (x, n) where x is the number of dihedral angles in
           the residue and n is the number of unique residues.
    batch: Array of residue angle sets.
    struct: Name of the structure the batch is from.
    res: Number of the residue the batch is from.
    real: The ground-truth data for this residue type.
    """
    if reference is None:
        return error
    with open(os.path.join(reference, res + ".csv"), "r") as f:
        reader = csv.reader(f, lineterminator="\n")
        correct = None
        for row in reader:
            if row[0] == struct and row[1] == resnum:
                correct = np.array([float(x) for x in row[4:]])
                break
        if correct is None:
            return error
        if error is None:
            error = []
        array_batch = np.array(batch)
        repeat_batch = np.concat([array_batch, array_batch - 360, array_batch + 360])
        batch_error = np.abs(repeat_batch - correct).min(0)
        error.append(batch_error.tolist())
        return error


def read_res_data(
    residue: str,
) -> tuple[np.ndarray | None, np.ndarray | None, np.ndarray | None]:
    heatmap = None
    angles = None
    error = None
    with open(os.path.join(indir, residue + ".csv"), "r") as f:
        reader = csv.reader(f, lineterminator="\n")
        batch: list[list[float]] | None = None
        structure: str
        resnum: str
        for row in reader:
            if batch is None:
                batch = [[float(x) for x in row[4:]]]
                structure = row[0]
                resnum = row[1]
            elif structure == row[0] and resnum == row[1]:
                batch.append([float(x) for x in row[4:]])
            else:
                heatmap = add_to_heatmap(heatmap, batch)
                angles = add_to_angles(angles, batch)
                error = add_to_error(error, batch, structure, residue, resnum)
                batch = [[float(x) for x in row[4:]]]
                structure = row[0]
                resnum = row[1]
        if batch is not None:
            heatmap = add_to_heatmap(heatmap, batch)
            angles = add_to_angles(angles, batch)
    return heatmap, angles, np.array(error) if error is not None else None


def plot_heatmap(heatmap: np.ndarray, name: str) -> Axes:
    plt.figure()
    ax: Axes = plt.subplot()
    heatmap = np.flip(heatmap, 1)
    ax.imshow(heatmap, "inferno_r", alpha=np.clip(heatmap, 0, 1))
    ax.set_xticks([x * 6 for x in range(12)], [str(x * 30) for x in range(12)])
    ax.set_yticks([x * 6 + 5 for x in range(12)], [str(330 - x * 30) for x in range(12)])
    ax.set_xlabel("Χ1")
    ax.set_ylabel("Χ2")
    ax.set_title(name)
    return ax


def plot_angles(angles: np.ndarray, name: str) -> Axes:
    plt.figure()
    ax: Axes = plt.subplot()
    ax.plot(angles / angles.sum(0))
    ax.legend([f"X{x + 1}" for x in range(angles.shape[1])])
    ax.set_xticks([x * 6 for x in range(12)], [f"{x * 30}°" for x in range(12)])
    ax.set_title(name)
    return ax


def plot_error(error: np.ndarray, name: str) -> Axes:
    plt.figure()
    ax: Axes = plt.subplot()
    ax.violinplot(error)
    ax.set_xticks(
        [x + 1 for x in range(error.shape[1])],
        [f"X{x + 1}" for x in range(error.shape[1])],
    )
    ax.set_yticks([x * 20 for x in range(10)], [f"{x * 20}°" for x in range(10)])
    ax.set_xlabel("angle")
    ax.set_ylabel("error")
    ax.set_title(name)
    return ax


def main() -> None:
    for res in resnames:
        heatmap, angles, error = read_res_data(res)
        if heatmap is not None:
            plot_heatmap(heatmap, res.upper())
            plt.savefig(os.path.join(outdir, res + "-heatmap.png"))
            plt.close()
        if angles is not None:
            plot_angles(angles, res.upper())
            plt.savefig(os.path.join(outdir, res + ".png"))
            plt.close()
        if error is not None:
            plot_error(error, res.upper())
            plt.savefig(os.path.join(outdir, res + "-error.png"))
            plt.close()


def parse_args() -> None:
    global indir, outdir, reference

    parser = ArgumentParser()
    parser.add_argument(
        "indir",
        nargs=1,
        type=str,
        help="A directory which contains dihedral angle data as output by the `process` subcommand.",
    )
    parser.add_argument(
        "outdir",
        nargs=1,
        type=str,
        help="A directory in which to place output information.",
    )
    parser.add_argument(
        "-r",
        "--reference",
        action="append",
        nargs="?",
        help="A directory in which to find ground-truth data.",
    )
    args = parser.parse_args()

    indir = args.indir[0]
    outdir = args.outdir[0]
    reference = args.reference[0] if args.reference is not None else None


if __name__ == "__main__":
    parse_args()
    main()
