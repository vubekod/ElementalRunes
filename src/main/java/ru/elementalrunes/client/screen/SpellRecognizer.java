package ru.elementalrunes.client.screen;

import java.util.List;
import ru.elementalrunes.game.SpellCatalog.Shape;

public final class SpellRecognizer {
    public record Point(double x, double y) {}

    public static Shape recognize(List<Point> points) {
        if (points.size() < 8) return null;
        double minX=Double.MAX_VALUE,minY=Double.MAX_VALUE,maxX=-Double.MAX_VALUE,maxY=-Double.MAX_VALUE;
        double length=0;
        for (int i=0;i<points.size();i++) {
            Point p=points.get(i); minX=Math.min(minX,p.x); minY=Math.min(minY,p.y); maxX=Math.max(maxX,p.x); maxY=Math.max(maxY,p.y);
            if (i>0) length+=dist(points.get(i-1),p);
        }
        double width=maxX-minX, height=maxY-minY;
        if (length < 24 || width < 9 && height < 9) return null;
        Point first=points.get(0), last=points.get(points.size()-1);
        double close=dist(first,last)/Math.max(1,length);
        int xTurns=turns(points,true), yTurns=turns(points,false);
        double straight=dist(first,last)/Math.max(1,length);
        double aspect=width/Math.max(1,height);
        double angular=angularTravel(points);
        double radialVariation=radialVariation(points);
        int corners=corners(points);

        if (close < 0.16 && corners >= 3 && aspect > 0.65 && aspect < 1.55
                && angular < Math.PI*3.2)
            return Shape.RECTANGLE;
        if (close < 0.20 && angular > Math.PI*2.7 && radialVariation < 0.34)
            return Shape.CIRCLE;
        // A spiral rotates around its center without the sharp direction changes of a zigzag.
        if (corners < 2 && angular > Math.PI*2.4 && radialVariation >= 0.18)
            return Shape.SPIRAL;
        // Waves are smooth; repeated sharp corners indicate a zigzag, even when it is wide.
        if (aspect > 2.35 && yTurns >= 2 && corners < 2) return Shape.WAVE;
        if (((yTurns >= 3 && xTurns <= 2) || (xTurns >= 3 && yTurns <= 2)
                || (xTurns + yTurns >= 4 && close > 0.24)) && corners >= 2) return Shape.ZIGZAG;
        if (straight > 0.78) return Shape.LINE;
        if (close < 0.22 && aspect > 0.65 && aspect < 1.55) return Shape.CIRCLE;
        return null;
    }

    private static int turns(List<Point> pts, boolean xAxis) {
        int previous=0, count=0;
        for (int i=2;i<pts.size();i++) {
            double a=coordinate(pts.get(i-1),xAxis)-coordinate(pts.get(i-2),xAxis);
            double b=coordinate(pts.get(i),xAxis)-coordinate(pts.get(i-1),xAxis);
            int sign=Math.abs(b)<1.2 ? 0 : b>0 ? 1 : -1;
            if (sign!=0 && previous!=0 && sign!=previous) count++;
            if (sign!=0) previous=sign;
        }
        return count;
    }
    private static double coordinate(Point p, boolean x) { return x?p.x:p.y; }
    private static double dist(Point a, Point b) { return Math.hypot(a.x-b.x,a.y-b.y); }
    private static double angularTravel(List<Point> points) {
        double cx=points.stream().mapToDouble(p->p.x).average().orElse(0), cy=points.stream().mapToDouble(p->p.y).average().orElse(0);
        double total=0, prev=Double.NaN;
        for (Point p:points) {
            double angle=Math.atan2(p.y-cy,p.x-cx);
            if (!Double.isNaN(prev)) {
                double d=angle-prev;
                while(d>Math.PI)d-=Math.PI*2; while(d<-Math.PI)d+=Math.PI*2;
                total+=Math.abs(d);
            }
            prev=angle;
        }
        return total;
    }
    private static int corners(List<Point> points) {
        int count = 0;
        int lastCorner = -10;
        for (int i = 3; i < points.size() - 3; i++) {
            if (i - lastCorner < 5) continue;
            Point before = points.get(i).equals(points.get(i - 3)) ? points.get(i - 2) : points.get(i - 3);
            Point center = points.get(i);
            Point after = points.get(i + 3);
            double ax = center.x - before.x, ay = center.y - before.y;
            double bx = after.x - center.x, by = after.y - center.y;
            double denominator = Math.hypot(ax, ay) * Math.hypot(bx, by);
            if (denominator < 1.0) continue;
            double cosine = Math.max(-1.0, Math.min(1.0, (ax * bx + ay * by) / denominator));
            if (Math.acos(cosine) > 0.78) { count++; lastCorner = i; }
        }
        return count;
    }
    private static double radialVariation(List<Point> points) {
        double cx=points.stream().mapToDouble(p->p.x).average().orElse(0), cy=points.stream().mapToDouble(p->p.y).average().orElse(0);
        double mean=points.stream().mapToDouble(p->Math.hypot(p.x-cx,p.y-cy)).average().orElse(1);
        double variance=points.stream().mapToDouble(p->{double d=Math.hypot(p.x-cx,p.y-cy)-mean;return d*d;}).average().orElse(0);
        return Math.sqrt(variance)/Math.max(1,mean);
    }
    private SpellRecognizer() {}
}
