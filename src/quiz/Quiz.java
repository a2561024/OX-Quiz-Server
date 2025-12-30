package quiz;

public class Quiz {

	private int id;
	private String desc;
	private String comment;
	private int category;
	private boolean answer;

	public Quiz(int id, String desc, String comment, int category, boolean answer) {
		this.id = id;
		this.desc = desc;
		this.comment = comment;
		this.category = category;
		this.answer = answer;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getDesc() {
		return desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	public int getCategory() {
		return category;
	}

	public void setCategory(int category) {
		this.category = category;
	}

	public boolean isAnswer() {
		return answer;
	}

	public void setAnswer(boolean answer) {
		this.answer = answer;
	}
}