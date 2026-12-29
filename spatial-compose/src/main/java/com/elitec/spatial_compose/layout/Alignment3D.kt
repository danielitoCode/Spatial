package com.elitec.spatial_compose.layout

/**
 * 3D alignment policies for layout axes.
 *
 * - [Start]: Aligns elements to the negative boundary of the axis (left for X, bottom for Y, back for Z).
 * - [Center]: Aligns elements symmetrically around the center of the axis.
 * - [End]: Aligns elements to the positive boundary of the axis (right for X, top for Y, front for Z).
 */
public enum class Alignment3D {
    Start,
    Center,
    End,
}
