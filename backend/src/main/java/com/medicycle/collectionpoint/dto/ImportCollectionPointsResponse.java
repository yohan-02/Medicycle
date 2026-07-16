package com.medicycle.collectionpoint.dto;

public class ImportCollectionPointsResponse {
    private final int imported;
    private final int candidates;
    private final String source;
    private final String note;

    public ImportCollectionPointsResponse(int imported, int candidates, String source, String note) {
        this.imported = imported;
        this.candidates = candidates;
        this.source = source;
        this.note = note;
    }

    public int getImported() { return imported; }
    public int getCandidates() { return candidates; }
    public String getSource() { return source; }
    public String getNote() { return note; }
}

