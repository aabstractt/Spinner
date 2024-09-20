package it.bitrule.spinner.event.editor;

import cn.nukkit.event.Event;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true) @Data
public final class RetrieveLinkTypesEvent extends Event {

    private @NonNull List<String> results = new ArrayList<>();
}