package com.r4l.waystone_organiser.storage;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.r4l.waystone_organiser.util.Folder;

import net.blay09.mods.waystones.util.WaystoneEntry;

public class FolderSet {

    private List<Folder> folders = new ArrayList<>();

    public List<Folder> getFolders() {
        if (folders == null) {
            folders = new ArrayList<>();
        }
        return folders;
    }

    public void setFolders(List<Folder> folders) {
        this.folders = folders != null ? folders : new ArrayList<>();
    }

    public Folder getFolder(int folderId) {
        for (Folder folder : getFolders()) {
            if (folder.getId() == folderId) {
                return folder;
            }
        }
        return null;
    }

    public boolean addToFolder(WaystoneEntry entry, int folderId) {
        Folder folder = getFolder(folderId);
        if (folder == null) {
            return false;
        }
        return folder.addEntry(entry);
    }

    public boolean removeFromFolder(WaystoneEntry entry, int folderId) {
        Folder folder = getFolder(folderId);
        if (folder == null) {
            return false;
        }
        return folder.removeEntry(entry);
    }

    public boolean removeFolder(int folderId) {
        Folder folder = getFolder(folderId);
        if (folder == null) {
            return false;
        }
        return getFolders().remove(folder);
    }

    public void addFolder(Folder folder) {
        getFolders().add(folder);
    }

    public int getFreeFolderId() {
        Set<Integer> usedIds = new HashSet<>();
        for (Folder folder : getFolders()) {
            usedIds.add(folder.getId());
        }

        int expectedId = 0;
        while (usedIds.contains(expectedId)) {
            expectedId++;
        }
        return expectedId;
    }
}