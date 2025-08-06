import java.util.*;

class Rect {
    public int left, top, right, bottom;

    public Rect(int left, int top, int right, int bottom) 
    {
        this.left = left;
        this.top = top;
        this.right = right;
        this.bottom = bottom;
    }
    
    public boolean intersects(Rect other) 
    {
        return !(this.right < other.left ||   
                 this.left > other.right ||   
                 this.bottom < other.top ||   
                 this.top > other.bottom);    
    }

	@Override
	public int hashCode() 
	{
		return Objects.hash(bottom, left, right, top);
	}

	@Override
	public boolean equals(Object obj) 
	{
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Rect other = (Rect) obj;
		return bottom == other.bottom && left == other.left && right == other.right && top == other.top;
	}
}

class Store
{
	public int size;
	public Rect rectangle;
	public Store(int size, Rect rectangle) {
		this.size = size;
		this.rectangle = rectangle;
	}
}

class Game {
    private List<List<Integer>> board; // 게임 보드 (2차원 리스트)
    private boolean first;             // 선공 여부
    private boolean passed;            // 마지막 턴에 패스했는지 여부
    public int size[][] = new int[10][17];
    public int oppSize[][] = new int[10][17];
    public Game(List<List<Integer>> board, boolean first) {
        this.board = board;
        this.first = first;
        this.passed = false;
    }
    
    public ArrayList<Store> findAllTens(List<List<Integer>> board, int size[][])
    {
    	ArrayList<Store> stores = new ArrayList<Store>();
        for (int r1 = 0; r1 < board.size(); r1++) 
        {
            for (int c1 = 0; c1 < board.get(r1).size(); c1++) 
            {
                ArrayList<Store> store = findTen(r1,c1,board,size);
                for(Store element : store)
                {
                	stores.add(element);
                }
            }
        }
        stores.sort((o1, o2) -> o2.size-o1.size);
        return stores;
    }
    
    public ArrayList<Store> findTen(int r1, int c1, List<List<Integer>> board, int sizeBoard[][])
    {
    	ArrayList<Store> stores = new ArrayList<Store>();
    	int[][] prefixSum = new int[10][17];
    	int[][] sizeSum = new int[10][17];
    	prefixSum[0][0] = board.get(r1).get(c1);
    	sizeSum[0][0] = sizeBoard[r1][c1];
    	int i=0;
    	while (r1 + i < 10) 
    	{
    	    int row = r1 + i;
    	    prefixSum[i][0] = board.get(row).get(c1);
    	    sizeSum[i][0] = sizeBoard[row][c1];
    	    if (i > 0) 
    	    {
    	        prefixSum[i][0] += prefixSum[i - 1][0];
    	        sizeSum[i][0] += sizeSum[i - 1][0];
    	    }
    	    if(prefixSum[i][0]>=10)
    	    {
    	    	if(prefixSum[i][0] == 10)
    	    	{
    	    		Rect rectangle = new Rect(c1, r1, c1, row);
    	    		int size = sizeSum[i][0];
    	    		if(board.get(row).get(c1)*board.get(r1).get(c1) != 0)
    	    		{
    	    			stores.add(new Store(size, rectangle));
    	    		}
    	    	}
    	    	break;
    	    }
    	    int j = 1;
    	    while (c1 + j < 17) 
    	    {
    	        int col = c1 + j;
    	        prefixSum[i][j] = board.get(row).get(col);
    	        sizeSum[i][j] = sizeBoard[row][col];
    	        if (i > 0) 
    	        {
    	            prefixSum[i][j] += prefixSum[i - 1][j];
    	            prefixSum[i][j] -= prefixSum[i - 1][j - 1];
    	            sizeSum[i][j] += sizeSum[i - 1][j];
    	            sizeSum[i][j] -= sizeSum[i - 1][j - 1];
    	        }
    	        prefixSum[i][j] += prefixSum[i][j - 1];
    	        sizeSum[i][j] += sizeSum[i][j - 1];
    	        if(prefixSum[i][j] >=10)
    	        {
        	    	if(prefixSum[i][j] == 10)
        	    	{
        	    		Rect rectangle = new Rect(c1, r1, col, row);
        	    		int size = sizeSum[i][j];
        	    		if(board.get(row).get(col)*board.get(r1).get(c1) != 0 || board.get(r1).get(col)*board.get(row).get(c1) != 0)
        	    		{
        	    			stores.add(new Store(size, rectangle));
        	    		}
        	    	}
    	        	break;
    	        }
    	        j++;
    	    }
    	    i++;
    	}
    	return stores;
    }
    
    public boolean evaluateMove(Store store, int score, List<List<Integer>> board, int size[][], int oppSize[][])
    {
    	List<List<Integer>> copied = new ArrayList<>();
    	int copySize[][] = new int[10][17];
    	int copyOppSize[][] = new int[10][17];
    	for (List<Integer> row : board) 
    	{
    	    copied.add(new ArrayList<>(row)); 
    	}
    	for(int i=0;i<10;i++)
    	{
    		for(int j=0;j<17;j++)
    		{
    			copyOppSize[i][j] = oppSize[i][j];
    			copySize[i][j] = size[i][j];
    		}
    	}
    	int startRow = store.rectangle.top;
    	int endRow = store.rectangle.bottom;
    	int startCol = store.rectangle.left;
    	int endCol = store.rectangle.right;
    	for(int i=startRow; i<=endRow; i++)
    	{
    		for(int j=startCol; j<=endCol; j++)
    		{
    			copied.get(i).set(j, 0);
    			copyOppSize[i][j] = 2;
    			copySize[i][j] = 0;
    		}
    	}
    	ArrayList<Store> stores = findAllTens(copied, copyOppSize); //가능한 상대의 선택들
        for(Store element : stores)
        {
        	int score1 = score - element.size;
        	if(score1 >= 0)
        	{
        		return true;
        	}
        	else
        	{
            	List<List<Integer>> copied1 = new ArrayList<>();
            	int copySize1[][] = new int[10][17];
            	int copyOppSize1[][] = new int[10][17];
            	for (List<Integer> row : copied) 
            	{
            		copied1.add(new ArrayList<>(row)); 
            	}
            	for(int i=0;i<10;i++)
            	{
            		for(int j=0;j<17;j++)
            		{
            			copyOppSize1[i][j] = copyOppSize[i][j];
            			copySize1[i][j] = copySize[i][j];
            		}
            	}
            	startRow = element.rectangle.top;
            	endRow = element.rectangle.bottom;
            	startCol = element.rectangle.left;
            	endCol = element.rectangle.right;
            	for(int i=startRow; i<=endRow; i++)
            	{
            		for(int j=startCol; j<=endCol; j++)
            		{
            			copied1.get(i).set(j, 0);
            			copySize1[i][j] = 2;
            			copyOppSize1[i][j] = 0;
            		}
            	}
            	ArrayList<Store> stores1 = findAllTens(copied1, copySize1); //내 두 번째 선택 
                for(Store element1 : stores1)
                {
                	int score2 = score1 + element1.size;
                	if(score2 > 1)
                	{
                		if(evaluateMove(element1,score2,copied1, copySize1, copyOppSize1)) 
                		{
                			break;
                		}
                		else
                		{
                			
                		}
                	}
                	else
                	{
                		return false;
                	}
                }
                
        	}
        }
    	return false;
    }
    
    public int[] calculateMove(int myTime, int oppTime) 
    {
    	ArrayList<Store> stores = findAllTens(board, size);
        for(Store element : stores)
        {
        	if(evaluateMove(element, element.size, board, size, oppSize))
        	{
        		return new int[] {element.rectangle.top, element.rectangle.left, element.rectangle.bottom, element.rectangle.right};
        	}
        }
        return null; // 유효한 사각형이 없으면 패스
    }

    // 상대방의 수를 받아 보드에 반영
    public void updateOpponentAction(int[] action, int time) {
        updateMove(action, false);
    }

    // 주어진 수를 보드에 반영 (칸을 0으로 지움)
    public void updateMove(int[] action, boolean isMyMove) {
        if (action == null) {
            passed = true;
            return;
        }
        int r1 = action[0], c1 = action[1], r2 = action[2], c2 = action[3];
        if(isMyMove)
        {
            for (int r = r1; r <= r2; r++) {
                for (int c = c1; c <= c2; c++) {
                    board.get(r).set(c, 0);
                    size[r][c] = 0;
                    oppSize[r][c] = 2;
                }
            }
        }
        else
        {
            for (int r = r1; r <= r2; r++) {
                for (int c = c1; c <= c2; c++) {
                    board.get(r).set(c, 0);
                    size[r][c] = 2;
                    oppSize[r][c] = 0;
                }
            }
        }
        passed = false;
    }
}

// 표준 입력을 통해 명령어를 처리하는 메인 클래스
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Game game = null;
        boolean first = false;

        while (sc.hasNextLine()) {
            String line = sc.nextLine();
            if (line.isEmpty()) continue;

            String[] parts = line.trim().split("\\s+");
            String command = parts[0];

            switch (command) {
                case "READY":
                    // 선공 여부 확인
                    String turn = parts[1];
                    first = turn.equals("FIRST");
                    System.out.println("OK");
                    System.out.flush();
                    break;

                case "INIT":
                    // 보드 초기화
                    List<List<Integer>> board = new ArrayList<>();
                    int size[][] = new int[10][17];
                    int oppSize[][] = new int[10][17];
                    for (int i = 1; i < parts.length; i++) {
                        String row = parts[i];
                        Arrays.fill(size[i-1], 1);
                        Arrays.fill(oppSize[i-1], 1);
                        List<Integer> boardRow = new ArrayList<>();
                        for (char c : row.toCharArray()) {
                            boardRow.add(Character.getNumericValue(c));
                        }
                        board.add(boardRow);
                    }
                    game = new Game(board, first);
                    game.size = size;
                    game.oppSize = oppSize;
                    break;

                case "TIME":
                    // 내 턴: 수 계산 및 실행
                    int myTime = Integer.parseInt(parts[1]);
                    int oppTime = Integer.parseInt(parts[2]);
                    int[] ret = game.calculateMove(myTime, oppTime);
                    game.updateMove(ret, true);
                    if (ret != null) {
                        System.out.printf("%d %d %d %d\n", ret[0], ret[1], ret[2], ret[3]);
                    } else {
                        System.out.println("-1 -1 -1 -1"); // 패스
                    }
                    System.out.flush();
                    break;

                case "OPP":
                    // 상대 턴 반영
                    int r1 = Integer.parseInt(parts[1]);
                    int c1 = Integer.parseInt(parts[2]);
                    int r2 = Integer.parseInt(parts[3]);
                    int c2 = Integer.parseInt(parts[4]);
                    int time = Integer.parseInt(parts[5]);
                    int[] opponentMove;
                    if (r1 == -1 && c1 == -1 && r2 == -1 && c2 == -1) {
                        opponentMove = null;
                    } else {
                        opponentMove = new int[]{r1, c1, r2, c2};
                    }
                    game.updateOpponentAction(opponentMove, time);
                    break;

                case "FINISH":
                    // 게임 종료
                    return;

                default:
                    // 잘못된 명령 처리
                    System.err.println("Invalid command: " + command);
                    System.exit(1);
                    break;
            }
        }
    }
}
