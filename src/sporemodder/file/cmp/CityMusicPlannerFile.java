package sporemodder.file.cmp;

import java.util.ArrayList;
import java.util.List;

import sporemodder.file.argscript.ArgScriptWriter;
import sporemodder.file.filestructures.StreamReader;

public class CityMusicPlannerFile {
    public static final int MAGIC = 0x504D4320;  //' CMP' in little endian
    public static final int VERSION = 1;

    public int rhythm;
    public int instrument;
    public final List<Integer> pitches = new ArrayList<Integer>();
    public final List<Float> durations = new ArrayList<Float>();
    public final List<Integer> ambiences = new ArrayList<Integer>();
    public final List<Float> volumes = new ArrayList<Float>();

	public void read(StreamReader stream) throws Exception {
        if (stream.readLEInt() != MAGIC)
            throw new Exception("Invalid magic.");

        int version = stream.readInt();
        if (version != VERSION)
            throw new Exception("Unsupported version: " + version);

        rhythm = stream.readInt();
        instrument = stream.readInt();

        int count = stream.readInt();
        for (int i = 0; i < count; i++) pitches.add(stream.readInt());
        for (int i = 0; i < count; i++) durations.add(stream.readFloat());

        count = stream.readInt();
        for (int i = 0; i < count; i++) ambiences.add(stream.readInt());

        count = stream.readInt();
        for (int i = 0; i < count; i++) volumes.add(stream.readFloat());
    }

    public ArgScriptWriter toArgScript() {
        ArgScriptWriter writer = new ArgScriptWriter();

        writer.command("Rhytm").arguments(rhythm);
        writer.command("Instrument").arguments(instrument);

        writer.command("Notes (Pitches & Durations)").startBlock();
        for (int i = 0; i < pitches.size(); i++) {
			writer.indentNewline();
            writer.arguments(pitches.get(i), durations.get(i));
        }
        writer.endBlock(); writer.commandEND();

        writer.command("Ambiences").arguments(ambiences);

        writer.command("Volumes").startBlock();
        writer.command("Ambiences").arguments(volumes.get(0));
        writer.command("Rhythm").arguments(volumes.get(1));
        writer.command("Notes").arguments(volumes.get(2));
        writer.endBlock(); writer.commandEND();

        return writer;
    }
}
