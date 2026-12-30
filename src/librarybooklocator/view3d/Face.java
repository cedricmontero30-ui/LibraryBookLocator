package librarybooklocator.view3d;

import java.awt.Color;

final class Face {

    final double[] x;
    final double[] y;
    final double[] z;
    final double nx;
    final double ny;
    final double nz;
    final double cx;
    final double cy;
    final double cz;
    final Color color;
    final boolean glows;
    final int priority;
    final boolean detail;

    Face anchor = this;
    int layer;
    int group;
    int rgb;

    Face(Vec3[] corners, Vec3 normal, Color color, boolean glows, int priority, boolean detail) {
        int n = corners.length;
        x = new double[n];
        y = new double[n];
        z = new double[n];
        double sx = 0;
        double sy = 0;
        double sz = 0;
        for (int i = 0; i < n; i++) {
            x[i] = corners[i].x();
            y[i] = corners[i].y();
            z[i] = corners[i].z();
            sx += x[i];
            sy += y[i];
            sz += z[i];
        }
        cx = sx / n;
        cy = sy / n;
        cz = sz / n;
        Vec3 unit = normal.unit();
        nx = unit.x();
        ny = unit.y();
        nz = unit.z();
        this.color = color;
        this.glows = glows;
        this.priority = priority;
        this.detail = detail;
    }
}
