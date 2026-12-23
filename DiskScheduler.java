// Name: Yasrib Yasir Farook
// COSC_423
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class DiskScheduler {
    private enum Algorithm { FCFS, LOOK, SSTF }

    private static class Request {
        final long arrivalTime;
        final int track;

        Request(long arrivalTime, int track) {
            this.arrivalTime = arrivalTime;
            this.track = track;
        }
    }

    private static class Result {
        final Algorithm algorithm;
        final long totalTime;
        final List<Integer> sequence;

        Result(Algorithm algorithm, long totalTime, List<Integer> sequence) {
            this.algorithm = algorithm;
            this.totalTime = totalTime;
            this.sequence = sequence;
        }
    }

    private static int selectRequest(List<Request> pending, int head,
                                     Algorithm algorithm, int direction) {
        if (algorithm == Algorithm.FCFS) {
            return 0;
        }

        int selected = -1;
        int shortest = Integer.MAX_VALUE;

        for (int i = 0; i < pending.size(); i++) {
            int difference = pending.get(i).track - head;

            // LOOK considers only requests in the current direction.
            if (algorithm == Algorithm.LOOK &&
                    ((direction == 1 && difference < 0) ||
                     (direction == -1 && difference > 0))) {
                continue;
            }

            int distance = Math.abs(difference);
            if (selected == -1 || distance < shortest) {
                selected = i;
                shortest = distance;
            }
        }
        return selected;
    }

    private static void printArrival(Request request, int head, Request target,
                                     List<Request> pending) {
        List<Integer> tracks = new ArrayList<>();
        for (Request r : pending) {
            tracks.add(r.track);
        }
        System.out.printf("[Time=%d] Adding request %d.%n",
                request.arrivalTime, request.track);
        System.out.printf("  Head @ %d.  Current target = %d Pending requests are now %s%n",
                head, target.track, tracks);
    }

    private static Result simulate(List<Request> requests, Algorithm algorithm) {
        long time = 0;
        int head = 0;
        int direction = 1;
        int next = 0;
        List<Request> pending = new ArrayList<>();
        List<Integer> sequence = new ArrayList<>();
        sequence.add(head);

        System.out.println("========================================================");
        System.out.println(algorithm);
        System.out.println("========================================================");

        while (next < requests.size() || !pending.isEmpty()) {
            // When idle, advance the clock to the next request arrival.
            if (pending.isEmpty() && next < requests.size()) {
                time = Math.max(time, requests.get(next).arrivalTime);
            }

            // Queue requests arriving at this scheduling instant.
            int firstArrival = next;
            while (next < requests.size() && requests.get(next).arrivalTime <= time) {
                pending.add(requests.get(next++));
            }

            int selected = selectRequest(pending, head, algorithm, direction);

            // LOOK reverses only when no pending request lies ahead.
            if (algorithm == Algorithm.LOOK && selected == -1) {
                direction = -direction;
                selected = selectRequest(pending, head, algorithm, direction);
            }

            Request target = pending.get(selected);
            for (int i = firstArrival; i < next; i++) {
                printArrival(requests.get(i), head, target, pending);
            }

            // Keep the current target in the queue until it is serviced.
            long finishTime = time + Math.abs(target.track - head);
            int movement = Integer.compare(target.track, head);

            // Log arrivals during the seek using the actual simulated head
            // position. New requests cannot change the selected target.
            while (next < requests.size() && requests.get(next).arrivalTime < finishTime) {
                Request arriving = requests.get(next++);
                pending.add(arriving);
                int currentHead = head + movement * (int) (arriving.arrivalTime - time);
                printArrival(arriving, currentHead, target, pending);
            }

            time = finishTime;
            head = target.track;
            pending.remove(selected);
            sequence.add(head);
            System.out.printf("[Time= %d] >>>>SERVICING track %d.%n", time, head);
        }

        System.out.println(algorithm);
        System.out.println("Total Run-Time: " + time);
        System.out.println("Servicing Sequence was: " + sequence);
        return new Result(algorithm, time, sequence);
    }

    public static void main(String[] args) throws FileNotFoundException {
        List<Request> requests = new ArrayList<>();

        try (Scanner input = new Scanner(new File("input.txt"))) {
            int numberOfTracks = input.nextInt();
            if (numberOfTracks <= 0) {
                throw new IllegalArgumentException("Number of tracks must be positive.");
            }

            long arrivalTime = 0;
            while (input.hasNext()) {
                int delta = input.nextInt();
                int track = input.nextInt();
                if (delta < 0 || track < 0 || track >= numberOfTracks) {
                    throw new IllegalArgumentException("Invalid request: " + delta + " " + track);
                }
                arrivalTime += delta;
                requests.add(new Request(arrivalTime, track));
            }
        }

        List<Result> results = new ArrayList<>();
        for (Algorithm algorithm : Algorithm.values()) {
            results.add(simulate(requests, algorithm));
        }

        System.out.println();
        System.out.println("Scheduler TotalTime TrackServiceSequence");
        System.out.println("_________________________________________");
        for (Result result : results) {
            System.out.printf("%-10s %-10d %s%n", result.algorithm,
                    result.totalTime, result.sequence);
        }
    }
}
