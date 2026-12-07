package kh.carbonvision.member.model.dto;

import lombok.Getter;

@Getter
public class PageInfo {
    private final int currentPage;
    private final int listCount;
    private final int pageLimit;
    private final int boardLimit;
    private final int maxPage;
    private final int startPage;
    private final int endPage;
    private final int startRow;
    private final int endRow;

    private PageInfo(int currentPage, int listCount, int pageLimit, int boardLimit,
                     int maxPage, int startPage, int endPage, int startRow, int endRow) {
        this.currentPage = currentPage;
        this.listCount = listCount;
        this.pageLimit = pageLimit;
        this.boardLimit = boardLimit;
        this.maxPage = maxPage;
        this.startPage = startPage;
        this.endPage = endPage;
        this.startRow = startRow;
        this.endRow = endRow;
    }

    public static PageInfo of(int currentPage, int listCount, int boardLimit, int pageLimit) {
        int maxPage = (int) Math.ceil((double) listCount / boardLimit);
        int safePage = Math.max(1, currentPage);
        if (maxPage > 0 && safePage > maxPage) {
            safePage = maxPage;
        }

        int startPage = (safePage - 1) / pageLimit * pageLimit + 1;
        int endPage = Math.min(startPage + pageLimit - 1, maxPage);

        int startRow = (safePage - 1) * boardLimit + 1;
        int endRow = startRow + boardLimit - 1;

        return new PageInfo(safePage, listCount, pageLimit, boardLimit,
                            maxPage, startPage, endPage, startRow, endRow);
    }
}