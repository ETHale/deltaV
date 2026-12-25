package com.deltav.deltavmod.block.entity;

import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.RangedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public final class BlockEntityHelpers {
    private BlockEntityHelpers() {}
        // override extraction methods for insertion-only sides so extraction doesn't work
    public static ResourceHandler<ItemResource> insertionOnly(
        ResourceHandler<ItemResource> handler, int start, int end) {
        return new DelegatingResourceHandler<>(
            RangedResourceHandler.of(handler, start, end)) {
        @Override
        public int extract(
            int index, ItemResource resource, int amount, TransactionContext transaction) {
            return 0;
        }

        @Override
        public int extract(
            ItemResource resource, int amount, TransactionContext transaction) {
                return 0;
            }
        };
    }

    // override insertion methods for extration-only sides so insertion doesn't work
    public static ResourceHandler<ItemResource> extractionOnly(
        ResourceHandler<ItemResource> handler, int start, int end) {
        return new DelegatingResourceHandler<>(
            RangedResourceHandler.of(handler, start, end)) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            return false;
        }

        @Override
        public int insert(
            int index, ItemResource resource, int amount, TransactionContext transaction) {
            return 0;
        }

        @Override
        public int insert(
            ItemResource resource, int amount, TransactionContext transaction) {
                return 0;
            }
        };
    }    
}
